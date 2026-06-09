package org.chench.extra.drawiox.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 首页配置类
 * 前后端分离架构下，后端只提供API服务，不提供静态页面
 * @author chench
 * @date 2025.08.09
 */
@Configuration
public class IndexConfig implements WebMvcConfigurer {
    // 前后端分离架构，静态页面由前端独立部署，后端只提供REST API
}