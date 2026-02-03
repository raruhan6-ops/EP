package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.UserSuggestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserSuggestionMapper extends BaseMapper<UserSuggestion> {

    @Select("SELECT * FROM user_suggestions WHERE diary_id = #{diaryId} ORDER BY created_at DESC")
    List<UserSuggestion> findByDiaryId(Long diaryId);

    @Select("SELECT * FROM user_suggestions WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<UserSuggestion> findRecentByUserId(Long userId, int limit);
}
