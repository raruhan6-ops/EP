package com.ep.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class DiaryDto {

    @Data
    public static class CreateRequest {
        private String title;
        @NotBlank(message = "Content is required")
        private String content;
        private String emotionTags; // JSON array
        private String images; // JSON array
        private Integer isDraft;
        private Integer isPublic;
        private Integer moodLevel;
        private Integer recordType; // 1=quick, 2=diary
    }

    @Data
    public static class UpdateRequest {
        private String title;
        private String content;
        private String emotionTags;
        private String images;
        private Integer isDraft;
        private Integer isPublic;
        private Integer moodLevel;
    }

    @Data
    public static class Response {
        private Long id;
        private Long userId;
        private Integer recordType;
        private String title;
        private String content;
        private String emotionTags;
        private String images;
        private Integer isDraft;
        private Integer isPublic;
        private Integer moodLevel;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Analysis data (optional)
        private AnalysisResponse analysis;
    }

    @Data
    public static class AnalysisResponse {
        private String status;
        private String emotionLabel;
        private Double sentimentScore;
        private Double confidence;
        private List<String> keywords;
        private LocalDateTime analyzedAt;
    }
}
