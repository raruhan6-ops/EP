package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("public_emotion_stats")
public class PublicEmotionStats {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate statDate;
    private String emotionLabel;
    private Integer count;
    private Integer uniqueUsers;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
