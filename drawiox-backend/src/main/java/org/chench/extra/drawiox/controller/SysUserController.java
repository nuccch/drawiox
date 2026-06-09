package org.chench.extra.drawiox.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.commons.lang3.RandomStringUtils;
import org.chench.extra.drawiox.core.RequestAttribute;
import org.chench.extra.drawiox.entity.SysUserEntity;
import org.chench.extra.drawiox.service.SysUserService;
import org.chench.extra.drawiox.constant.Constant;
import org.chench.extra.drawiox.util.IdWorker;
import org.chench.extra.drawiox.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 系统用户管理控制器
 * 提供用户注册、信息查询、账户启用/禁用等管理接口
 * @author chench
 * @date 2025.04.14
 */
@RestController
@RequestMapping("/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户注册接口
     * @param user 包含用户名和密码的用户实体
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/register")
    public R register(@RequestBody SysUserEntity user) {
        SysUserEntity dbUser = sysUserService.getUserByName(user.getUserName());
        if (dbUser != null) {
            return R.error("该用户名已被注册");
        }
        String salt = RandomStringUtils.randomAlphanumeric(20);
        String password = DigestUtil.sha256Hex(user.getPassword() + salt);
        user.setPassword(password);
        user.setSalt(salt);
        user.setUserId(IdWorker.getId());
        user.setCreateTime(new Date());
        sysUserService.saveOrUpdate(user);
        return R.success("注册成功");
    }

    /**
     * 禁用指定用户账户
     * @param userId 要禁用的用户ID
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/disable/{userId}")
    public R disable(@PathVariable  String userId) {
        SysUserEntity user = this.sysUserService.getUserById(Long.valueOf(userId));
        if (user == null) {
            return R.error("用户不存在");
        }

        user.setStatus(Constant.STATUS_DISABLED);
        this.sysUserService.saveOrUpdate(user);
        return R.success("禁用成功");
    }

    /**
     * 启用指定用户账户
     * @param userId 要启用的用户ID
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/enable/{userId}")
    public R enable(@PathVariable  String userId) {
        SysUserEntity user = this.sysUserService.getUserById(Long.valueOf(userId));
        if (user == null) {
            return R.error("用户不存在");
        }

        user.setStatus(Constant.STATUS_ENABLE);
        this.sysUserService.saveOrUpdate(user);
        return R.success("启用成功");
    }

    /**
     * 分页查询用户列表（仅管理员可访问）
     * @param params 查询参数，包含分页信息和筛选条件
     * @return 包含分页用户列表的结果对象
     */
    @RequestMapping("/list")
    public R list(@RequestBody Map<String, Object> params) {
        if (!RequestAttribute.getUser().getUserName().equals(Constant.ADMIN_CODE)) {
            return R.error("非管理员不能访问此接口");
        }

        IPage<SysUserEntity> page = sysUserService.getUserPageList(params);
        List<SysUserEntity> data = page.getRecords();
        for (SysUserEntity entity : data) {
            entity.setPassword("");
            entity.setSalt("");
            entity.setLoginIp("");
        }
        return R.success("查询成功", page);
    }

    /**
     * 获取当前登录用户的信息
     * 前后端分离架构下，前端通过此接口获取当前登录用户信息
     * @return 包含当前用户信息的结果对象
     */
    @GetMapping("/info")
    public R info() {
        SysUserEntity user = RequestAttribute.getUser();
        if (user == null) {
            return R.error("用户未登录");
        }
        user.setPassword("");
        user.setSalt("");
        user.setLoginIp("");
        return R.success("获取成功", user);
    }

    /**
     * 更新用户信息
     * @param user 用户信息 {@link SysUserEntity}
     * @return 更新结果
     */
    @PostMapping("/updateProfile")
    public R updateProfile(@RequestBody SysUserEntity user) {
        Long currentUserId = RequestAttribute.getUser().getUserId();
        SysUserEntity entity = sysUserService.getUserById(currentUserId);
        if (entity == null) {
            return R.error("用户不存在");
        }
        entity.setNickName(user.getNickName());
        entity.setEmail(user.getEmail());
        entity.setModifyTime(new Date());
        sysUserService.saveOrUpdate(entity);
        return R.success("更新成功");
    }
}
