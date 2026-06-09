package org.chench.extra.drawiox.core;

import org.chench.extra.drawiox.entity.SysUserEntity;

/**
 * 请求上下文持有者
 * 使用ThreadLocal存储当前请求的用户信息，便于在请求处理链中获取登录用户
 * @author chench
 * @date 2025.04.14
 */
public class RequestAttribute {
    /** 存储当前线程的用户信息 */
    private static final ThreadLocal<SysUserEntity> users = new ThreadLocal<>();

    /**
     * 设置当前请求的用户信息
     * @param user 用户实体
     */
    public static void putUser(SysUserEntity user) {
        users.set(user);
    }

    /**
     * 获取当前请求的用户信息
     * @return 用户实体
     */
    public static SysUserEntity getUser() {
        return users.get();
    }
}
