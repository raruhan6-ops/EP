package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.dto.DiaryDto.Response;
import com.ep.entity.Diary;
import com.ep.entity.User;
import com.ep.repository.DiaryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/emotion-logs")
@RequiredArgsConstructor
public class EmotionLogController {

    private final DiaryMapper diaryMapper;
    private final com.ep.service.PublicAggregationService aggregationService;

    /**
     * Quick mood log - simplified emotion entry
     * FUN-201: Log current emotion with single tap
     */
    @PostMapping
    public ApiResponse<Response> logMood(
            @AuthenticationPrincipal User user,
            @RequestBody QuickLogRequest request) {

        Diary diary = new Diary();
        diary.setUserId(user.getId());
        diary.setRecordType(1); // Quick log
        diary.setEmotionTags(request.getEmotion());
        diary.setMoodLevel(request.getMoodLevel());
        diary.setContent("Quick mood: " + request.getEmotion());
        diary.setIsDraft(0);
        diary.setIsPublic(0);
        diary.setCreatedAt(LocalDateTime.now());
        diary.setUpdatedAt(LocalDateTime.now());

        diaryMapper.insert(diary);

        // Async aggregation
        try {
            aggregationService.updateAggregate(request.getEmotion(), 1);
        } catch (Exception e) {
            // Log error but don't fail request
        }

        Response response = new Response();
        response.setId(diary.getId());
        response.setRecordType(1);
        response.setEmotionTags(diary.getEmotionTags());
        response.setMoodLevel(diary.getMoodLevel());
        response.setCreatedAt(diary.getCreatedAt());

        return ApiResponse.success(response);
    }

    /**
     * AI-MOD-002: Batch sync offline logs
     */
    @PostMapping("/batch")
    public ApiResponse<Integer> batchSync(
            @AuthenticationPrincipal User user,
            @RequestBody java.util.List<QuickLogRequest> requests) {

        int count = 0;
        for (QuickLogRequest req : requests) {
            try {
                Diary diary = new Diary();
                diary.setUserId(user.getId());
                diary.setRecordType(1); // Quick log
                diary.setEmotionTags(req.getEmotion());
                diary.setMoodLevel(req.getMoodLevel());
                diary.setContent("Quick mood: " + req.getEmotion());
                diary.setIsDraft(0);
                diary.setIsPublic(0);
                diary.setCreatedAt(LocalDateTime.now());
                diary.setUpdatedAt(LocalDateTime.now());
                diaryMapper.insert(diary);

                aggregationService.updateAggregate(req.getEmotion(), 1);
                count++;
            } catch (Exception e) {
                // Continue with next
            }
        }

        return ApiResponse.success(count);
    }

    @lombok.Data
    public static class QuickLogRequest {
        private String emotion; // HAPPY, SAD, etc.
        private Integer moodLevel; // 1-5

        public String getEmotion() {
            return emotion;
        }

        public void setEmotion(String emotion) {
            this.emotion = emotion;
        }

        public Integer getMoodLevel() {
            return moodLevel;
        }

        public void setMoodLevel(Integer moodLevel) {
            this.moodLevel = moodLevel;
        }
    }
}
