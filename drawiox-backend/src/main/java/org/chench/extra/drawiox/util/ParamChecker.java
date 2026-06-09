package org.chench.extra.drawiox.util;

import org.chench.extra.drawiox.exception.DrawException;

import java.util.Map;

/**
 * 检查参数
 * @author chench
 * @date 2025.04.14
 */
public class ParamChecker {

    /**
     * 检查value是否为空，抛出异常
     * @param params 参数集合
     * @param key 键
     * @param errMsg 错误消息
     */
    public static void blank(Map<String, Object> params, String key, String errMsg) {
        if (!StrUtil.isNotBlank(params.get(key))) {
            throw new DrawException(errMsg);
        }
    }
}
