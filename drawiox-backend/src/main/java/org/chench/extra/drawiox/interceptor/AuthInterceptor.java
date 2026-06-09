package org.chench.extra.drawiox.interceptor;

import org.chench.extra.drawiox.constant.Constant;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.entity.SysUserEntity;
import org.chench.extra.drawiox.entity.SysUserTokenEntity;
import org.chench.extra.drawiox.service.SysUserService;
import org.chench.extra.drawiox.service.SysUserTokenService;
import org.chench.extra.drawiox.exception.DrawException;
import org.chench.extra.drawiox.core.RequestAttribute;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

/**
 * 身份认证拦截器
 * 验证请求头中的Token，实现接口访问权限控制
 * @author chench
 * @date 2025.04.14
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Autowired
    private SysUserTokenService sysUserTokenService;

    @Autowired
    private SysUserService sysUserService;

    /**
     * 请求预处理
     * 在Controller方法调用之前验证用户Token是否有效
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器
     * @return true-验证通过，false-验证失败
     */
    @Override
    public boolean preHandle(@NotNull HttpServletRequest request,
                             @NotNull HttpServletResponse response,
                             @NotNull Object handler) {
        String token = getToken(request);
        if (StrUtil.isNotBlank(token)) {
            SysUserTokenEntity tokenData = sysUserTokenService.getTokenEntity(token);
            if (tokenData == null || tokenData.getExpireTime().before(new Date())) {
                throw new DrawException("无效的token", 401);
            }
            SysUserEntity user = sysUserService.getUserById(tokenData.getUserId());
            user.setPassword("");
            user.setSalt("");
            RequestAttribute.putUser(user);
        } else {
            throw new DrawException("无效的请求，缺少权限标识");
        }
        return true;
    }

    /**
     * 请求后处理
     * Controller方法调用之后执行，用于处理视图渲染之前的操作
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器
     * @param modelAndView 视图模型
     */
    @Override
    public void postHandle(@NotNull HttpServletRequest request,
                           @NotNull HttpServletResponse response,
                           @NotNull Object handler, ModelAndView modelAndView) {
        // 视图渲染之前的处理逻辑
    }

    /**
     * 请求完成后处理
     * 在视图渲染完成之后执行，用于清理资源等
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器
     * @param ex 异常对象
     */
    @Override
    public void afterCompletion(@NotNull HttpServletRequest request,
                                @NotNull HttpServletResponse response,
                                @NotNull Object handler, Exception ex) {
        // 请求完成后的清理工作
    }

    /**
     * 从请求中获取Token
     * 优先从请求头获取，若不存在则从请求参数获取
     * @param req HTTP请求对象
     * @return token字符串
     */
    private String getToken(HttpServletRequest req) {
        if (StrUtil.isNotBlank(req.getHeader(Constant.KEY_AUTHORIZATION))) {
            return req.getHeader(Constant.KEY_AUTHORIZATION);
        } else {
            return req.getParameter(Constant.KEY_AUTHORIZATION);
        }
    }
}