package org.chench.extra.drawiox.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * 分页工具
 *
 * @author chench
 * @date 2025.04.23
 */
public class PageUtil {

    /**
     * 获取分页参数
     * @param params 参数
     * @return 分页参数 {@link Page}
     */
    public static <T> IPage<T> getPage(Map<String, Object> params) {
        Object page = params.get("page");
        Object limit = params.get("size");
        IPage<T> iPage = new Page<>();
        if (page != null && StringUtils.isNotBlank(page.toString())) {
            iPage.setCurrent(Long.parseLong(page.toString()));
        }
        if (limit != null && StringUtils.isNotBlank(limit.toString())) {
            iPage.setSize(Long.parseLong(limit.toString()));
        }
        return iPage;
    }
}
