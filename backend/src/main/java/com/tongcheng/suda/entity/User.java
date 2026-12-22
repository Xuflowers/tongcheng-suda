package com.tongcheng.suda.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账号实体，对应 user 表。
 * 所有角色共用一张表，寄件人不是一种账号类型（见 ADR 0004）。
 */
@Data
public class User {

    private Long id;
    private String phone;
    private String password;
    private String nickname;
    /** USER 普通用户 / RIDER 骑手 / ADMIN 管理员 */
    private String role;
    /** 1 正常，0 禁用 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
