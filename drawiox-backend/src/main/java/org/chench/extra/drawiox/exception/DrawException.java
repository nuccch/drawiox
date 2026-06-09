package org.chench.extra.drawiox.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * 绘图业务异常类
 * 用于抛出绘图相关的业务异常，如文件不存在、权限不足等
 * @author chench
 * @date 2025.04.14
 */
@Getter
@Setter
public class DrawException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** 异常消息 */
    private String msg;
    /** HTTP状态码，默认为500 */
    private int status = 500;

    public DrawException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public DrawException(String msg, Throwable e) {
        super(msg, e);
        this.msg = msg;
    }

    public DrawException(String msg, int status) {
        super(msg);
        this.msg = msg;
        this.status = status;
    }

    public DrawException(String msg, int status, Throwable e) {
        super(msg, e);
        this.msg = msg;
        this.status = status;
    }

    @Override
    public String getMessage() {
        return this.msg;
    }
}
