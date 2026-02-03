package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("emotion_tags")
public class EmotionTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code; // HAPPY, SAD, ANGRY, etc.
    private String nameZh; // 开心
    private String nameEn; // Happy
    private String emoji; // 😊
    private String color; // #FFD93D
    private Integer sortOrder;
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
