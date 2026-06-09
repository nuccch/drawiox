package org.chench.extra.drawiox.constant;

/**
 * 系统常量定义类
 * 定义系统中使用的公共常量，如管理员账号、状态码、请求头key等
 * @author chench
 * @date 2025.04.14
 */
public class Constant {
    /** 管理员账号 */
    public static final String ADMIN_CODE = "admin";

    /** 请求头：Authorization，用于传递JWT Token */
    public static final String KEY_AUTHORIZATION = "Authorization";

    /** 用户状态：启用 */
    public static final int STATUS_ENABLE = 1;

    /** 用户状态：禁用 */
    public static final int STATUS_DISABLED = 0;

    /** 业务状态码：成功 */
    public static final int STATUS_SUCCESS = 200;

    /** 业务状态码：禁止访问 */
    public static final int STATUS_FORBIDDEN = 403;

    /** 业务状态码：服务器内部错误 */
    public static final int STATUS_ERROR = 500;
}
