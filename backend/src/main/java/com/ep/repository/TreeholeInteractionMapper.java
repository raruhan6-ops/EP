package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.TreeholeInteraction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TreeholeInteractionMapper extends BaseMapper<TreeholeInteraction> {

    @Select("SELECT COUNT(*) FROM treehole_interactions WHERE treehole_id = #{treeholeId} AND user_id = #{userId} AND interaction_type = 'LIKE'")
    int hasLiked(Long treeholeId, Long userId);
}
