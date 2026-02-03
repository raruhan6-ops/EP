package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.DiaryEmotionResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DiaryEmotionResultMapper extends BaseMapper<DiaryEmotionResult> {

    @Select("SELECT * FROM diary_emotion_result WHERE diary_id = #{diaryId} ORDER BY created_at DESC LIMIT 1")
    DiaryEmotionResult findLatestByDiaryId(Long diaryId);
}
