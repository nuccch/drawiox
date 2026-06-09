package org.chench.extra.drawiox.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.entity.DrawFileEntity;

import java.util.Map;

/**
 * 绘图文件查询条件包装器
 * 继承MyBatis Plus的QueryWrapper，用于构建绘图文件的复杂查询条件
 * @author chench
 * @date 2025.04.23
 */
public class DrawFileWrapper extends QueryWrapper<DrawFileEntity> implements BaseQueryWrapper {

    /**
     * 设置绘图文件的查询参数
     * @param params 查询参数Map，支持parentDirId、name、userId、isDelete、isDir、shared、modifyTimeBegin、orderCol、orderType
     */
    @Override
    public void setParams(Map<String, Object> params) {
        // 特殊处理parentDirId，包括0的情况
        if (params.containsKey("parentDirId")) {
            this.eq("parent_dir_id", params.get("parentDirId"));
        }
        if (StrUtil.isNotBlank(params.get("name"))) {
            this.like("name", params.get("name"));
        }
        if (StrUtil.isNotBlank(params.get("userId"))) {
            this.eq("user_id", params.get("userId"));
        }
        if (StrUtil.isNotBlank(params.get("isDelete"))) {
            this.eq("is_delete", params.get("isDelete"));
        }
        if (StrUtil.isNotBlank(params.get("isDir"))) {
            this.eq("is_dir", params.get("isDir"));
        }
        if (StrUtil.isNotBlank(params.get("shared"))) {
            this.eq("shared", params.get("shared"));
        }
        if (StrUtil.isNotBlank(params.get("modifyTimeBegin"))) {
            this.ge("modify_time", params.get("modifyTimeBegin"));
        }
        if (StrUtil.isNotBlank(params.get("orderCol"))) {
            if ("desc".equals(params.get("orderType"))) {
                this.orderByDesc(params.get("orderCol").toString());
            } else {
                this.orderByAsc(params.get("orderCol").toString());
            }
        } else {
            this.orderByAsc("is_dir");
            this.orderByDesc("create_time");
        }
    }
}
