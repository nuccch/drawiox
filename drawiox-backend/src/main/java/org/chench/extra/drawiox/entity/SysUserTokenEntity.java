package org.chench.extra.drawiox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户登录信息
 * @author chench
 * @date 2025.04.14
 */
@TableName("sys_user_token")
@Getter
@Setter
public class SysUserTokenEntity implements Serializable {
    /** 用户ID */
    @TableId(type = IdType.INPUT)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /** token */
    private String token;

    /** 登录时间 */
    private Date loginTime;

    /** 过期时间 */
    private Date expireTime;

    /** 更新时间 */
    private Date modifyTime;
}