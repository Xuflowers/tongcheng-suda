package com.tongcheng.suda.common;

/**
 * 当前登录用户的线程上下文。
 * 请求结束时必须清理，避免线程复用造成身份串号。
 */
public final class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    /**
     * 取当前用户 ID，未登录直接抛 401，供业务层做归属校验。
     */
    public static Long requireUserId() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 取当前用户角色，未登录抛 401。
     */
    public static String requireRole() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user.getRole();
    }

    /**
     * 校验当前用户是否为指定角色，否则抛 403。
     */
    public static void requireRole(String expectedRole, String message) {
        if (!expectedRole.equals(requireRole())) {
            throw new BusinessException(403, message);
        }
    }
}
