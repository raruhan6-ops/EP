package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data; // Keep @Data but manual overrides take precedence

import java.time.LocalDateTime;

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

    // Manual Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getEmotionLabel() {
        return emotionLabel;
    }

    public void setEmotionLabel(String emotionLabel) {
        this.emotionLabel = emotionLabel;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getVisible() {
        return visible;
    }

    public void setVisible(Integer visible) {
        this.visible = visible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
