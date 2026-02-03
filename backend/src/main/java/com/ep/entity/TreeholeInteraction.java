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

    // Manual Getters/Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTreeholeId() {
        return treeholeId;
    }

    public void setTreeholeId(Long treeholeId) {
        this.treeholeId = treeholeId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
