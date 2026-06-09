package org.chench.extra.drawiox.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 绘图文件存储配置类
 * 配置绘图文件的存储路径等参数
 * @author chench
 * @date 2025.08.09
 */
@Configuration
@ConfigurationProperties(prefix = "draw-file")
@Getter
@Setter
public class DrawFileConfig {
    /** 绘图文件的存储路径 */
    private String storagePath;
}
