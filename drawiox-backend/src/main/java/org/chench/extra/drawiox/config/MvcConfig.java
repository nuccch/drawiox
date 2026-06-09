package org.chench.extra.drawiox.config;

import org.chench.extra.drawiox.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * MVC配置类
 * 配置请求拦截器，用于接口权限验证
 * @author chench
 * @date 2025.04.14
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Autowired
    private AuthInterceptor authInterceptor;

    /**
     * 添加身份认证拦截器
     * 配置需要拦截和排除的URL路径模式
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> authUrlPatterns = new ArrayList<>();
        authUrlPatterns.add("/draw/**");
        authUrlPatterns.add("/api/**");
        authUrlPatterns.add("/user/list");
        authUrlPatterns.add("/user/info");
        authUrlPatterns.add("/logout");
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(authUrlPatterns)
                .excludePathPatterns("/draw/export");
    }
}