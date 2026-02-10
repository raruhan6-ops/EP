package com.ep.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("emotion_agg_bucket")
public class EmotionAggBucket {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String bucketType; // HOUR/DAY

    private LocalDateTime bucketStart;

    private String emotionLabel;

    private Integer count;

    private LocalDateTime updatedAt;
}
