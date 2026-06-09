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
 * 图文件
 * @author chench
 * @date 2025.04.14
 */
@TableName("draw_file")
@Getter
@Setter
public class DrawFileEntity implements Serializable {
    /** 主键ID */
    @TableId
    @JsonSerialize(using = ToStringSerializer.class)
    private Long drawId;

    /** 用户ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /** 文件名称 */
    private String name;

    /** 文件后缀 */
    private String fileSuffix;

    /** 文件地址 */
    private String fileAddr;

    /** 标签 */
    private String tag;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date modifyTime;

    /** 是否共享 */
    private Integer shared;

    /** 是否删除 */
    private Integer isDelete;

    /** 是否是目录 */
    private Integer isDir;

    /** 父目录id */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentDirId;

    /** 查看次数 */
    private Integer watchTotal;

    /** 文件内容（不存储） */
    @TableField(exist = false)
    private String content;

    @TableField(exist = false)
    private String base64;

    @TableField(exist = false)
    private String submitNickName;
}
