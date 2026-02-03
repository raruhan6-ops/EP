package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.dto.DiaryDto.Response;
import com.ep.dto.DiaryDto.CreateRequest;
import com.ep.dto.DiaryDto.UpdateRequest;
import com.ep.dto.DiaryDto.AnalysisResponse;
import com.ep.entity.User;
import com.ep.service.DiaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryService diaryService;

    @GetMapping
    public ApiResponse<List<Response>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return diaryService.listDiaries(user, from, to);
    }

    @GetMapping("/{id}")
    public ApiResponse<Response> get(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return diaryService.getDiary(user, id);
    }

    @PostMapping
    public ApiResponse<Response> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateRequest request) {
        return diaryService.createDiary(user, request);
    }

    @PutMapping("/{id}")
    public ApiResponse<Response> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequest request) {
        return diaryService.updateDiary(user, id, request);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return diaryService.deleteDiary(user, id);
    }

    /**
     * Trigger AI analysis for a diary entry
     * POST /api/diary/{id}/analyze
     */
    @PostMapping("/{id}/analyze")
    public ApiResponse<AnalysisResponse> analyze(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return diaryService.triggerAnalysis(user, id);
    }

    /**
     * Get analysis results for a diary (poll endpoint for async)
     * GET /api/diary/{id}/analysis
     */
    @GetMapping("/{id}/analysis")
    public ApiResponse<AnalysisResponse> getAnalysis(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        ApiResponse<Response> diary = diaryService.getDiary(user, id);
        if (!diary.isSuccess()) {
            return ApiResponse.error("DIARY_001", "Diary not found");
        }
        AnalysisResponse analysis = diary.getData().getAnalysis();
        if (analysis == null) {
            return ApiResponse.error("ANALYSIS_002", "No analysis available yet");
        }
        return ApiResponse.success(analysis);
    }
}
