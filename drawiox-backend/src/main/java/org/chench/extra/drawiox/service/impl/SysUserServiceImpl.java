package org.chench.extra.drawiox.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.chench.extra.drawiox.mapper.SysUserMapper;
import org.chench.extra.drawiox.service.SysUserService;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.wrapper.SysUserWrapper;
import org.chench.extra.drawiox.util.PageUtil;
import org.chench.extra.drawiox.entity.SysUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户管理服务实现类
 * 实现用户相关的业务逻辑
 * @author chench
 * @date 2025.04.23
 */
@Service
public class SysUserServiceImpl implements SysUserService {
    /** 用于昵称缓存同步的对象 */
    private static final Object obj = new Object();
    /** 用户昵称缓存，key为userId，value为nickName */
    private static final Map<Long, String> userNameCache = new HashMap<>();

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 根据登录用户名获取用户信息
     * @param userName 用户名
     * @return 用户实体对象，若不存在则返回null
     */
    @Override
    public SysUserEntity getUserByName(String userName) {
        Map<String, Object> params = new HashMap<>(1);
        params.put("user_name", userName);
        List<SysUserEntity> users = userMapper.selectByMap(params);
        return users.size() > 0 ? users.get(0) : null;
    }

    /**
     * 根据用户ID获取用户昵称（带缓存）
     * @param userId 用户ID
     * @return 用户昵称
     */
    @Override
    public String getNickName(Long userId) {
        synchronized (obj) {
            String nickName = userNameCache.get(userId);
            if (StrUtil.isNotBlank(nickName)) {
                return nickName;
            }
            SysUserEntity user = getUserById(userId);
            if (user != null) {
                userNameCache.put(user.getUserId(), user.getNickName());
            }
            return user.getNickName();
        }
    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户实体对象
     */
    @Override
    public SysUserEntity getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    /**
     * 保存或更新用户信息
     * @param entity 用户实体
     */
    @Override
    public void saveOrUpdate(SysUserEntity entity) {
        SysUserEntity user = userMapper.selectById(entity.getUserId());
        if (user == null) {
            userMapper.insert(entity);
        } else {
            userMapper.updateById(entity);
        }
    }

    /**
     * 获取所有用户列表
     * @return 用户实体列表
     */
    @Override
    public List<SysUserEntity> getUserList() {
        return userMapper.getUserList();
    }

    /**
     * 分页查询用户列表
     * @param params 查询参数，包含分页信息和筛选条件
     * @return 分页后的用户列表
     */
    @Override
    public IPage<SysUserEntity> getUserPageList(Map<String, Object> params) {
        IPage<SysUserEntity> page = PageUtil.getPage(params);

        SysUserWrapper wrapper = new SysUserWrapper();
        wrapper.setParams(params);
        return userMapper.selectPage(page, wrapper);
    }
}
