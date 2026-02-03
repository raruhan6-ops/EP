package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("diary_emotion_result")
public class DiaryEmotionResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long diaryId;
    private String provider;
    private String providerVersion;
    private String status; // PENDING, SUCCESS, FAILED
    private String emotionLabel;
    private BigDecimal sentimentScore;
    private BigDecimal confidence;
    private String keywords; // JSON array
    private String extraMetrics; // JSON
    private String errorMessage;
    private LocalDateTime analyzedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
