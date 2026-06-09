package org.chench.extra.drawiox.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.entity.SysUserEntity;

import java.util.Map;

/**
 * 用户查询条件包装器
 * 继承MyBatis Plus的QueryWrapper，用于构建用户的复杂查询条件
 * @author chench
 * @date 2025.04.23
 */
public class SysUserWrapper extends QueryWrapper<SysUserEntity> implements BaseQueryWrapper {

    /**
     * 设置用户的查询参数
     * @param params 查询参数Map，支持nickName、userName、isDelete、status
     */
    @Override
    public void setParams(Map<String, Object> params) {
        if (StrUtil.isNotBlank(params.get("nickName"))) {
            this.like("nick_name", params.get("nickName"));
        }
        if (StrUtil.isNotBlank(params.get("userName"))) {
            this.like("user_name", params.get("userName"));
        }
        if (StrUtil.isNotBlank(params.get("isDelete"))) {
            this.eq("is_delete", params.get("isDelete"));
        }
        if (StrUtil.isNotBlank(params.get("status"))) {
            this.eq("status", params.get("status"));
        }
        this.ne("user_name", "admin");
        this.orderByDesc("create_time");
    }
}
