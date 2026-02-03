package com.ep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ep.dto.ApiResponse;
import com.ep.dto.DiaryDto.Response;
import com.ep.dto.DiaryDto.CreateRequest;
import com.ep.dto.DiaryDto.UpdateRequest;
import com.ep.dto.DiaryDto.AnalysisResponse;
import com.ep.entity.Diary;
import com.ep.entity.DiaryEmotionResult;
import com.ep.entity.User;
import com.ep.repository.DiaryEmotionResultMapper;
import com.ep.repository.DiaryMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiaryService {

    private final DiaryMapper diaryMapper;
    private final DiaryEmotionResultMapper emotionResultMapper;
    private final EmotionAnalysisService analysisService;
    private final ObjectMapper objectMapper;

    public ApiResponse<List<Response>> listDiaries(User user, String from, String to) {
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getUserId, user.getId())
                .orderByDesc(Diary::getCreatedAt);

        List<Diary> diaries = diaryMapper.selectList(wrapper);
        List<Response> responses = diaries.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(responses);
    }

    public ApiResponse<Response> getDiary(User user, Long id) {
        Diary diary = diaryMapper.selectById(id);

        if (diary == null || !diary.getUserId().equals(user.getId())) {
            return ApiResponse.error("DIARY_001", "Diary not found");
        }

        Response response = toResponse(diary);

        // Load analysis if exists
        DiaryEmotionResult analysis = emotionResultMapper.findLatestByDiaryId(id);
        if (analysis != null) {
            response.setAnalysis(toAnalysisResponse(analysis));
        }

        return ApiResponse.success(response);
    }

    public ApiResponse<Response> createDiary(User user, CreateRequest request) {
        Diary diary = new Diary();
        diary.setUserId(user.getId());
        diary.setTitle(request.getTitle());
        diary.setContent(request.getContent());
        diary.setEmotionTags(request.getEmotionTags());
        diary.setImages(request.getImages());
        diary.setIsDraft(request.getIsDraft() != null ? request.getIsDraft() : 0);
        diary.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : 0);
        diary.setMoodLevel(request.getMoodLevel());
        diary.setRecordType(request.getRecordType() != null ? request.getRecordType() : 2);
        diary.setCreatedAt(LocalDateTime.now());
        diary.setUpdatedAt(LocalDateTime.now());

        diaryMapper.insert(diary);

        // AI-ANA-001: Trigger async analysis for non-draft entries
        if (diary.getIsDraft() == 0 && diary.getContent() != null && !diary.getContent().isEmpty()) {
            analysisService.analyzeAsync(diary.getId(), user.getId());
        }

        return ApiResponse.success(toResponse(diary));
    }

    public ApiResponse<Response> updateDiary(User user, Long id, UpdateRequest request) {
        Diary diary = diaryMapper.selectById(id);

        if (diary == null || !diary.getUserId().equals(user.getId())) {
            return ApiResponse.error("DIARY_001", "Diary not found");
        }

        boolean contentChanged = request.getContent() != null &&
                !request.getContent().equals(diary.getContent());

        if (request.getTitle() != null)
            diary.setTitle(request.getTitle());
        if (request.getContent() != null)
            diary.setContent(request.getContent());
        if (request.getEmotionTags() != null)
            diary.setEmotionTags(request.getEmotionTags());
        if (request.getImages() != null)
            diary.setImages(request.getImages());
        if (request.getIsDraft() != null)
            diary.setIsDraft(request.getIsDraft());
        if (request.getIsPublic() != null)
            diary.setIsPublic(request.getIsPublic());
        if (request.getMoodLevel() != null)
            diary.setMoodLevel(request.getMoodLevel());
        diary.setUpdatedAt(LocalDateTime.now());

        diaryMapper.updateById(diary);

        // Re-analyze if content changed and not a draft
        if (contentChanged && diary.getIsDraft() == 0) {
            analysisService.analyzeAsync(diary.getId(), user.getId());
        }

        return ApiResponse.success(toResponse(diary));
    }

    public ApiResponse<Void> deleteDiary(User user, Long id) {
        Diary diary = diaryMapper.selectById(id);

        if (diary == null || !diary.getUserId().equals(user.getId())) {
            return ApiResponse.error("DIARY_001", "Diary not found");
        }

        diaryMapper.deleteById(id);

        return ApiResponse.success(null);
    }

    /**
     * Trigger manual analysis for a diary
     */
    public ApiResponse<AnalysisResponse> triggerAnalysis(User user, Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);

        if (diary == null || !diary.getUserId().equals(user.getId())) {
            return ApiResponse.error("DIARY_001", "Diary not found");
        }

        DiaryEmotionResult result = analysisService.analyze(diaryId, user.getId());

        if (result == null) {
            return ApiResponse.error("ANALYSIS_001", "Analysis failed");
        }

        return ApiResponse.success(toAnalysisResponse(result));
    }

    private Response toResponse(Diary diary) {
        Response response = new Response();
        response.setId(diary.getId());
        response.setUserId(diary.getUserId());
        response.setRecordType(diary.getRecordType());
        response.setTitle(diary.getTitle());
        response.setContent(diary.getContent());
        response.setEmotionTags(diary.getEmotionTags());
        response.setImages(diary.getImages());
        response.setIsDraft(diary.getIsDraft());
        response.setIsPublic(diary.getIsPublic());
        response.setMoodLevel(diary.getMoodLevel());
        response.setCreatedAt(diary.getCreatedAt());
        response.setUpdatedAt(diary.getUpdatedAt());
        return response;
    }

    private AnalysisResponse toAnalysisResponse(DiaryEmotionResult result) {
        AnalysisResponse response = new AnalysisResponse();
        response.setStatus(result.getStatus());
        response.setEmotionLabel(result.getEmotionLabel());
        if (result.getSentimentScore() != null) {
            response.setSentimentScore(result.getSentimentScore().doubleValue());
        }
        if (result.getConfidence() != null) {
            response.setConfidence(result.getConfidence().doubleValue());
        }
        if (result.getKeywords() != null) {
            try {
                response.setKeywords(objectMapper.readValue(result.getKeywords(),
                        new TypeReference<List<String>>() {
                        }));
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
        response.setAnalyzedAt(result.getAnalyzedAt());
        return response;
    }
}
