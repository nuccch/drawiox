package org.chench.extra.drawiox.service;

import org.chench.extra.drawiox.entity.SysUserTokenEntity;

/**
 * 用户Token管理服务接口
 * 处理用户登录令牌创建、验证和失效等操作
 * @author chench
 * @date 2025.04.23
 */
public interface SysUserTokenService {
    /**
     * 创建用户登录令牌
     * @param userId 用户ID
     * @return 生成的token字符串
     */
    String createToken(Long userId);

    /**
     * 根据token获取令牌实体
     * @param token 令牌字符串
     * @return 令牌实体对象
     */
    SysUserTokenEntity getTokenEntity(String token);

    /**
     * 用户退出登录，删除令牌
     * @param userId 用户ID
     */
    void logout(Long userId);
}
