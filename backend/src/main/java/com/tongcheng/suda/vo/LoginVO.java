package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录成功返回体，前端据此保存 token 并跳转到对应角色的首页。
 */
@Data
@Builder
public class LoginVO {

    private Long userId;
    private String token;
    /** USER / RIDER / ADMIN */
    private String role;
    private String nickname;
    /** 骑手审核状态，非骑手为 null */
    private String auditStatus;
}
