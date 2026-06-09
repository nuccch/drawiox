package org.chench.extra.drawiox.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * API欢迎页控制器
 * 提供API服务的基本信息，用于前后端分离架构下的后端服务验证
 * @author chench
 * @date 2025.06.06
 */
@RestController
public class IndexController {

    /**
     * 返回API服务的基本信息
     * @return 包含API名称、版本和描述的Map对象
     */
    @GetMapping("/")
    public Map<String, Object> index() {
        Map<String, Object> result = new HashMap<>();
        result.put("name", "DrawioX API");
        result.put("version", "1.0.0");
        result.put("description", "DrawioX绘图工具后端API服务");
        result.put("message", "欢迎使用DrawioX API，请访问前端页面进行操作");
        return result;
    }
}