package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.SuggestionTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SuggestionTemplateMapper extends BaseMapper<SuggestionTemplate> {

    @Select("SELECT * FROM suggestion_templates WHERE emotion_label = #{emotionLabel} AND is_active = 1 ORDER BY sort_order LIMIT #{limit}")
    List<SuggestionTemplate> findByEmotionLabel(String emotionLabel, int limit);

    @Select("SELECT * FROM suggestion_templates WHERE is_active = 1 ORDER BY sort_order")
    List<SuggestionTemplate> findAllActive();
}
