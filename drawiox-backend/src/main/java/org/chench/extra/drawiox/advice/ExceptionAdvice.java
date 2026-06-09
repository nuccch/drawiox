package org.chench.extra.drawiox.advice;

import lombok.extern.slf4j.Slf4j;
import org.chench.extra.drawiox.exception.DrawException;
import org.chench.extra.drawiox.vo.R;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

/**
 * 全局异常处理控制器
 * 前后端分离架构下，统一返回JSON格式的错误信息
 * @author chench
 * @date 2025.04.14
 */
@Slf4j
@ControllerAdvice
public class ExceptionAdvice {

    /**
     * 处理自定义的业务异常（DrawException）
     * @param req HTTP请求对象
     * @param e 业务异常
     * @return 统一格式的错误响应
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(value = DrawException.class)
    @ResponseBody
    public ResponseEntity<R> drawExceptionHandler(HttpServletRequest req, DrawException e) {
        log.error("handle draw exception, uri:{}", req.getRequestURI(), e);
        R result = R.error(e.getStatus(), e.getMsg());
        
        // 401未授权错误返回特定的HTTP状态码
        if (e.getStatus() == 401) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 处理其他类型的异常
     * @param req HTTP请求对象
     * @param e 异常对象
     * @return 统一格式的错误响应
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ResponseEntity<R> exceptionHandler(HttpServletRequest req, Exception e) {
        log.error("handle exception, uri:{}", req.getRequestURI(), e);
        R result = R.error(e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
}