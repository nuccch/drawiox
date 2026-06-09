package org.chench.extra.drawiox.controller;

import lombok.extern.slf4j.Slf4j;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.servlet.ServletUtil;
import org.chench.extra.drawiox.core.RequestAttribute;
import org.chench.extra.drawiox.entity.SysUserEntity;
import org.chench.extra.drawiox.service.SysUserService;
import org.chench.extra.drawiox.service.SysUserTokenService;
import org.chench.extra.drawiox.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import static org.chench.extra.drawiox.constant.Constant.STATUS_FORBIDDEN;

/**
 * 用户认证控制器
 * 处理用户登录、登出等认证相关接口
 * @author chench
 * @date 2025.04.13
 */
@Slf4j
@RestController
public class SubjectController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserTokenService sysUserTokenService;

    /**
     * 用户登录接口
     * @param userName 用户名
     * @param password 密码
     * @param request HTTP请求对象，用于获取客户端IP
     * @return 包含token和用户信息的的结果对象
     */
    @GetMapping("/login")
    public R login(@RequestParam("userName") String userName, @RequestParam("password") String password, HttpServletRequest request) {
        log.info("login userName:{}", userName);
        SysUserEntity user = sysUserService.getUserByName(userName);
        if (user == null) {
            return R.error("用户不存在");
        }

        // 账号不存在、密码错误
        if (!user.getPassword().equals(DigestUtil.sha256Hex(password + user.getSalt()))) {
            return R.error("用户名或密码不正确");
        }
        if (user.getStatus() == 0) {
            // 用户被禁用
            return R.error(STATUS_FORBIDDEN, "用户已被禁止登录");
        }
        String token = sysUserTokenService.createToken(user.getUserId());
        user.setLoginIp(ServletUtil.getClientIP(request));
        sysUserService.saveOrUpdate(user);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("nickName", user.getNickName());
        result.put("userName", user.getUserName());
        return R.success("登录成功", result);
    }

    /**
     * 用户退出登录接口
     * 清除当前用户的登录token信息
     * @return 包含操作结果的结果对象
     */
    @GetMapping("/logout")
    public R logout() {
        log.info("logout: {}", RequestAttribute.getUser().getUserId());
        sysUserTokenService.logout(RequestAttribute.getUser().getUserId());
        return R.success("退出成功");
    }

}
