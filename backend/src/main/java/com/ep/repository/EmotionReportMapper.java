package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.EmotionReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EmotionReportMapper extends BaseMapper<EmotionReport> {

    @Select("SELECT * FROM emotion_report WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<EmotionReport> findRecentByUserId(Long userId, int limit);

    @Select("SELECT * FROM emotion_report WHERE user_id = #{userId} AND report_type = #{reportType} ORDER BY created_at DESC LIMIT 1")
    EmotionReport findLatestByType(Long userId, String reportType);
}
