package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.entity.User;
import com.ep.entity.UserSuggestion;
import com.ep.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    /**
     * Get suggestions for a diary entry
     */
    @GetMapping("/diary/{diaryId}")
    public ApiResponse<List<SuggestionResponse>> getForDiary(
            @AuthenticationPrincipal User user,
            @PathVariable Long diaryId) {

        List<UserSuggestion> suggestions = suggestionService.getSuggestions(diaryId);

        List<SuggestionResponse> responses = suggestions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(responses);
    }

    /**
     * Generate new suggestions for a diary
     */
    @PostMapping("/diary/{diaryId}/generate")
    public ApiResponse<List<SuggestionResponse>> generate(
            @AuthenticationPrincipal User user,
            @PathVariable Long diaryId) {

        List<UserSuggestion> suggestions = suggestionService.generateSuggestions(diaryId, user.getId());

        List<SuggestionResponse> responses = suggestions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(responses);
    }

    /**
     * AI-SUG-003: Submit feedback for a suggestion
     */
    @PostMapping("/{id}/feedback")
    public ApiResponse<Void> feedback(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {

        Integer feedback = body.get("feedback");
        if (feedback == null) {
            return ApiResponse.error("SUGGESTION_002", "Feedback value required");
        }

        return suggestionService.recordFeedback(id, user.getId(), feedback);
    }

    private SuggestionResponse toResponse(UserSuggestion s) {
        SuggestionResponse r = new SuggestionResponse();
        r.setId(s.getId());
        r.setEmotionLabel(s.getEmotionLabel());
        r.setSuggestionType(s.getSuggestionType());
        r.setContent(s.getContent());
        r.setFeedback(s.getFeedback());
        r.setCreatedAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null);
        return r;
    }

    @lombok.Data
    public static class SuggestionResponse {
        private Long id;
        private String emotionLabel;
        private String suggestionType;
        private String content;
        private Integer feedback;
        private String createdAt;
    }
}
