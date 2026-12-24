package com.tongcheng.suda.common;

/**
 * 当前登录账号解析：登录态由账号模块（token）提供，接入前以请求头标识。
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long require(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }
}
