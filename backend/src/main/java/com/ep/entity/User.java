package com.ep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String email;
    private String password;
    private String avatarUrl;
    private String nickname;
    private Integer gender;
    private LocalDate birthday;
    private String bio;
    private String settings;

    private Integer role; // 1=user, 2=admin
    private Integer status; // 1=normal, 2=frozen, 3=deleted
    private LocalDateTime lastLoginAt;
    private Integer emailVerified;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
