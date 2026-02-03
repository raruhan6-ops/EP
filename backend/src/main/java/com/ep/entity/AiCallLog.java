package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_call_logs")
public class AiCallLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long diaryId;
    private String provider; // ALIYUN
    private String action; // SENTIMENT_ANALYSIS
    private Integer inputLength; // Text length (not content)
    private Integer latencyMs;
    private String status; // SUCCESS, FAILED, TIMEOUT
    private String errorCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
