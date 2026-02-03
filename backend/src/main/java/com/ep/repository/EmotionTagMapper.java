package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.EmotionTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EmotionTagMapper extends BaseMapper<EmotionTag> {

    @Select("SELECT * FROM emotion_tags WHERE is_active = 1 ORDER BY sort_order")
    List<EmotionTag> findAllActive();
}
