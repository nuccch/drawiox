package org.chench.extra.drawiox.wrapper;

import java.util.Map;

/**
 * 查询条件包装器接口
 * 定义设置查询参数的方法，用于MyBatis Plus条件查询
 * @author chench
 * @date 2025.04.23
 */
public interface BaseQueryWrapper {

    /**
     * 设置查询参数
     * @param params 包含查询条件的Map对象
     */
    void setParams(Map<String, Object> params);
}
