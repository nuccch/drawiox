package org.chench.extra.drawiox.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.chench.extra.drawiox.entity.SysUserEntity;

import java.util.List;
import java.util.Map;

/**
 * 系统用户管理服务接口
 * 定义用户相关的业务操作方法
 * @author chench
 * @date 2025.08.09
 */
public interface SysUserService {
    /**
     * 根据登录用户名获取用户信息
     * @param userName 用户名
     * @return 用户实体对象，若不存在则返回null
     */
    SysUserEntity getUserByName(String userName);

    /**
     * 根据用户ID获取用户昵称
     * @param userId 用户ID
     * @return 用户昵称
     */
    String getNickName(Long userId);

    /**
     * 根据用户ID获取完整的用户信息
     * @param userId 用户ID
     * @return 用户实体对象
     */
    SysUserEntity getUserById(Long userId);

    /**
     * 保存或更新用户信息
     * @param entity 用户实体
     */
    void saveOrUpdate(SysUserEntity entity);

    /**
     * 获取所有用户列表
     * @return 用户实体列表
     */
    List<SysUserEntity> getUserList();

    /**
     * 分页查询用户列表
     * @param params 查询参数，包含分页信息和筛选条件
     * @return 分页后的用户列表
     */
    IPage<SysUserEntity> getUserPageList(Map<String, Object> params);
}
