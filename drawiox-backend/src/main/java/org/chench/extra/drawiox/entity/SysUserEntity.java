package org.chench.extra.drawiox.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户信息
 * @author chench
 * @date 2025.04.14
 */
@TableName("sys_user")
@Getter
@Setter
public class SysUserEntity implements Serializable {
    @TableId
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /** 用户账号 */
    private String userName;

    /** email */
    private String email;

    /** 密码 */
    private String password;

    /** 用户昵称 */
    private String nickName;

    /** 盐加密 */
    private String salt;

    /** 帐号状态（1正常 0停用） */
    private Integer status;

    /** 删除标志（0 存在 1代表删除） */
    private Integer isDelete;

    /** 最后登录IP */
    private String loginIp;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date modifyTime;

    /** 最后登录时间 */
    @TableField(exist = false)
    private Date lastLoginTime;
}
