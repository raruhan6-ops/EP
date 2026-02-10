package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.EmotionAggBucket;
import org.apache.ibatis.annotations.Mapper;

import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface EmotionAggBucketMapper extends BaseMapper<EmotionAggBucket> {

    @Update("UPDATE emotion_agg_bucket SET count = count + 1, updated_at = NOW() " +
            "WHERE bucket_type = #{bucketType} AND bucket_start = #{bucketStart} AND emotion_label = #{emotionLabel}")
    int incrementCount(String bucketType, LocalDateTime bucketStart, String emotionLabel);
}
