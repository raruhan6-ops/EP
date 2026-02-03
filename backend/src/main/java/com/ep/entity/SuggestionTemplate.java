package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("suggestion_templates")
public class SuggestionTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String emotionLabel; // HAPPY, SAD, ANGRY, etc.
    private String suggestionType; // COMFORT, ACTION, REFLECTION
    private String contentZh; // Chinese content
    private String contentEn; // English content
    private Integer sortOrder;
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
