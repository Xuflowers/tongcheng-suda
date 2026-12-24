package com.tongcheng.suda.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户，由 JWT 拦截器解析后放入线程上下文。
 */
@Data
@AllArgsConstructor
public class CurrentUser {

    private Long id;
    private String role;
}
