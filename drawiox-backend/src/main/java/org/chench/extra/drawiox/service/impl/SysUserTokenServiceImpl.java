package org.chench.extra.drawiox.service.impl;

import cn.hutool.cache.CacheUtil;
import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.entity.SysUserTokenEntity;
import org.chench.extra.drawiox.mapper.SysUserTokenMapper;
import org.chench.extra.drawiox.service.SysUserTokenService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户Token管理服务实现类
 * 实现用户登录令牌创建、验证和失效等业务逻辑
 * @author chench
 * @date 2025.04.23
 */
@Service
public class SysUserTokenServiceImpl implements SysUserTokenService, InitializingBean {
    /** Token过期时间：12小时 */
    private final static int EXPIRE = 3600 * 12;

    /** Token缓存，30分钟过期，用于减少数据库查询 */
    private TimedCache<String, String> tokenCache = CacheUtil.newTimedCache(30 * 60 * 1000);

    @Override
    public void afterPropertiesSet() throws Exception {
        // 每秒检查并清理过期的缓存key
        tokenCache.schedulePrune(1000);
    }

    @Autowired
    private SysUserTokenMapper userTokenMapper;

    /**
     * 创建用户登录令牌
     * @param userId 用户ID
     * @return 生成的token字符串
     */
    @Override
    public String createToken(Long userId) {
        //生成一个token
        String token = UUID.randomUUID().toString();

        //当前时间
        Date now = new Date();
        //过期时间
        Date expireTime = new Date(now.getTime() + EXPIRE * 1000);

        //判断是否生成过token
        SysUserTokenEntity tokenEntity = userTokenMapper.selectById(userId);
        if (tokenEntity == null) {
            tokenEntity = new SysUserTokenEntity();
            tokenEntity.setUserId(userId);
            tokenEntity.setToken(token);
            tokenEntity.setLoginTime(now);
            tokenEntity.setModifyTime(now);
            tokenEntity.setExpireTime(expireTime);
            //保存token
            userTokenMapper.insert(tokenEntity);
        } else {
            tokenEntity.setLoginTime(now);
            tokenEntity.setToken(token);
            tokenEntity.setModifyTime(now);
            tokenEntity.setExpireTime(expireTime);
            //更新token
            userTokenMapper.updateById(tokenEntity);
        }
        return token;
    }

    /**
     * 根据token获取令牌实体（带缓存）
     * @param token 令牌字符串
     * @return 令牌实体对象
     */
    @Override
    public SysUserTokenEntity getTokenEntity(String token) {
        String data = tokenCache.get(token);
        if (StrUtil.isNotBlank(data)) {
            return JSONUtil.toBean(data, SysUserTokenEntity.class);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("token", token);
        List<SysUserTokenEntity> tokenList = userTokenMapper.selectByMap(params);
        if (tokenList.size() > 0) {
            tokenCache.put(token, JSONUtil.toJsonStr(tokenList.get(0)));
            return tokenList.get(0);
        }
        return null;
    }

    @Override
    public void logout(Long userId) {
        SysUserTokenEntity entity = new SysUserTokenEntity();
        entity.setToken(UUID.randomUUID().toString());
        entity.setUserId(userId);
        userTokenMapper.updateById(entity);
    }
}
