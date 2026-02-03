package com.ep.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ep.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM users WHERE email = #{email} AND status = 1")
    User findByEmail(String email);

    @Select("SELECT * FROM users WHERE username = #{username} AND status = 1")
    User findByUsername(String username);
}
