create database drawiox DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

-- 在MySQL 8.0+执行可能会报错
grant all privileges on `drawiox`.* to `drawiox`@`%` identified by 'drawiox';

-- 针对MySQL 8.0+，按如下步骤添加用户并授权
-- 1. 创建用户（如果还不存在）
CREATE USER 'drawiox'@'%' IDENTIFIED BY 'drawiox';
-- 2. 授权
GRANT ALL PRIVILEGES ON drawiox.* TO 'drawiox'@'%';
-- 3. 刷新权限（通常 GRANT 之后会自动刷新，但加上也不会有害）
FLUSH PRIVILEGES;


drop table if exists `draw_file`;
create table `draw_file`
(
    `draw_id`       bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       bigint(20) NOT NULL COMMENT '用户ID',
    `name`          varchar(50) NOT NULL COMMENT '文件名称',
    `file_suffix`   varchar(50) NOT NULL default 'dr' COMMENT '文件后缀',
    `file_addr`     varchar(50) COMMENT '文件地址',
    `tag`           varchar(50) COMMENT '标签',
    `shared`        int(11) NOT NULL default 0 COMMENT '是否共享，0：不共享，1：共享',
    `is_delete`     int(11) NOT NULL default 0 COMMENT '是否删除',
    `is_dir`        int(11) NOT NULL default 0 COMMENT '是否是目录',
    `parent_dir_id` bigint(20) NOT NULL default 0 COMMENT '父目录id',
    `watch_total`   int(11) NOT NULL default 0 COMMENT '查看次数',
    `create_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`draw_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT '绘图信息表';

drop table if exists `sys_user`;
create table `sys_user`
(
    `user_id`       bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_name`     varchar(64) NOT NULL COMMENT '用户名',
    `email`         varchar(64) NOT NULL COMMENT 'email',
    `password`      varchar(64) NOT NULL COMMENT '密码',
    `nick_name`     varchar(64) NOT NULL COMMENT '用户昵称',
    `salt`          varchar(64) NOT NULL COMMENT '盐加密',
    `status`        int(11) NOT NULL default 1 COMMENT '帐号状态（1正常 0停用）',
    `is_delete`     int(11) NOT NULL default 0 COMMENT '是否删除',
    `login_ip`      varchar(64) COMMENT '最后登录IP',
    `create_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT '用户信息表';

drop table if exists `sys_user_token`;
create table `sys_user_token`
(
    `user_id`     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `token`       varchar(64) NOT NULL COMMENT 'token',
    `login_time`  timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    `expire_time` timestamp COMMENT '过期时间',
    `modify_time` timestamp COMMENT '更新时间',
    PRIMARY KEY (`user_id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT '用户登录信息表';
