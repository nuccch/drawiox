package org.chench.extra.drawiox;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * DrawioX应用启动类
 * 绘图工具后端服务，基于Spring Boot构建
 * @author chench
 * @date 2025.04.14
 */
@SpringBootApplication
@MapperScan(basePackages = "org.chench.extra.drawiox.mapper")
public class DrawioXApplication extends SpringBootServletInitializer {

    /**
     * 应用启动入口
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(DrawioXApplication.class, args);
    }

    /**
     * 配置Spring Boot应用
     * 支持war包部署到外部Tomcat
     * @param builder Spring应用构建器
     * @return 配置后的构建器
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(DrawioXApplication.class);
    }
}