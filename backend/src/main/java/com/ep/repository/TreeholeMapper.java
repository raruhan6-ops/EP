package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.Treehole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TreeholeMapper extends BaseMapper<Treehole> {

    @Select("SELECT * FROM treeholes WHERE is_visible = 1 ORDER BY created_at DESC LIMIT #{limit}")
    List<Treehole> findRecent(int limit);

    @Select("SELECT * FROM treeholes WHERE is_visible = 1 ORDER BY like_count DESC LIMIT #{limit}")
    List<Treehole> findHot(int limit);
}
