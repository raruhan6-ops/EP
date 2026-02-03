package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("emotion_report")
public class EmotionReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String reportType; // DAILY, WEEKLY, KEYWORD
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String inputsSnapshot; // JSON of input parameters
    private String reportContent; // Generated report text
    private String topEmotions; // JSON array of top emotions
    private String keywords; // JSON array of keywords

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
