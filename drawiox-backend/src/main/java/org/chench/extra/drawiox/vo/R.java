package org.chench.extra.drawiox.vo;

import lombok.Getter;
import lombok.Setter;
import org.chench.extra.drawiox.constant.Constant;

import java.util.HashMap;

/**
 * 响应结果
 * @author chench
 * @date 2025.04.23
 */
@Setter
@Getter
public class R extends HashMap<String, Object> {
    /**
     * 状态码
     */
    public static final String KEY_STATUS = "status";
    private String status;

    /**
     * 返回内容
     */
    public static final String KEY_MSG = "msg";
    private String msg;

    /**
     * 数据对象
     */
    public static final String KEY_DATA = "data";
    private String data;

    /**
     * 初始化一个新创建的 AjaxResult 对象，使其表示一个空消息。
     */
    public R() {
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     */
    public R(int code, String msg) {
        super.put(KEY_STATUS, code);
        super.put(KEY_MSG, msg);
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     * @param data 数据对象
     */
    public R(int code, String msg, Object data) {
        super.put(KEY_STATUS, code);
        super.put(KEY_MSG, msg);
        if (data != null) {
            super.put(KEY_DATA, data);
        }
    }

    /**
     * 返回成功消息
     *
     * @return 成功消息
     */
    public static R success() {
        return R.success("操作成功");
    }

    /**
     * 返回成功数据
     *
     * @return 成功消息
     */
    public static R success(Object data) {
        return R.success("操作成功", data);
    }

    /**
     * 返回成功消息
     *
     * @param msg 返回内容
     * @return 成功消息
     */
    public static R success(String msg) {
        return R.success(msg, null);
    }

    /**
     * 返回成功消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 成功消息
     */
    public static R success(String msg, Object data) {
        return new R(Constant.STATUS_SUCCESS, msg, data);
    }

    /**
     * 返回错误消息
     *
     * @return
     */
    public static R error() {
        return R.error("操作失败");
    }

    /**
     * 返回错误消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static R error(String msg) {
        return R.error(msg, null);
    }

    /**
     * 返回错误消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 警告消息
     */
    public static R error(String msg, Object data) {
        return new R(Constant.STATUS_ERROR, msg, data);
    }

    /**
     * 返回错误消息
     *
     * @param code 状态码
     * @param msg  返回内容
     * @return 警告消息
     */
    public static R error(int code, String msg) {
        return new R(code, msg, null);
    }

}