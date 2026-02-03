package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("treehole_interactions")
public class TreeholeInteraction {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long treeholeId;
    private Long userId;
    private String interactionType; // LIKE

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
