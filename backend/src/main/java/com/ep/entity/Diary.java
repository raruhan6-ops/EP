package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("diaries")
public class Diary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer recordType; // 1=quick log, 2=diary
    private String title;
    private String content;
    private String emotionTags; // JSON array
    private String images; // JSON array
    private Integer isDraft;
    private Integer isPublic;
    private Integer moodLevel; // 1-5

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
