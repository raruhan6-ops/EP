package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_suggestions")
public class UserSuggestion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long diaryId;
    private Long templateId;
    private String emotionLabel;
    private String suggestionType;
    private String content;
    private Integer feedback; // 1 = helpful, 0 = not helpful, null = no feedback

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    private LocalDateTime feedbackAt;
}
