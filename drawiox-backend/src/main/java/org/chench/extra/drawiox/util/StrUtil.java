package org.chench.extra.drawiox.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 字符串工具
 * @author chench
 * @date 2025.04.23
 */
public class StrUtil extends StringUtils {

    /**
     * 判断对象是否不为空
     * @param value 待判断对象
     * @return true/false
     */
    public static boolean isNotBlank(Object value) {
        return value != null && !value.toString().trim().equals("");
    }
}
