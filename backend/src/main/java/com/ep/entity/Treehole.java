package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("treeholes")
public class Treehole {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String content;
    private String emotionLabel;
    private Integer likeCount;
    @TableField("is_visible")
    private Integer visible;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
