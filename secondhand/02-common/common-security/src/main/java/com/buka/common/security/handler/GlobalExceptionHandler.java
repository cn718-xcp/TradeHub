package com.buka.common.security.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.SaTokenException;
import com.buka.common.core.exception.BusinessException;
import com.buka.common.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：将 Sa-Token 未登录/Token 无效等转为 HTTP 401 + Result.code=401，
 * 避免直接抛出 500，便于前端统一跳转登录页。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleNotLogin(NotLoginException e) {
        log.warn("未登录或 Token 无效: type={}, message={}", e.getType(), e.getMessage());
        return Result.unauthorized(resolveNotLoginMessage(e));
    }

    @ExceptionHandler(SaTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleSaToken(SaTokenException e) {
        log.warn("Sa-Token 鉴权失败: {}", e.getMessage());
        return Result.unauthorized("登录状态无效，请重新登录");
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBusiness(BusinessException e) {
        int code = e.getCode() != null ? e.getCode() : 500;
        // 对于401错误，使用专门的unauthorized方法
        if (code == 401) {
            return Result.unauthorized(e.getMessage());
        }
        // 其他业务错误，保持HTTP 200，但返回对应的业务码
        Result<Void> result = Result.error(e.getMessage());
        result.setCode(code);
        return result;
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleRuntime(RuntimeException e) {
        log.error("业务运行时异常", e);
        // 运行时异常统一返回500业务码，但HTTP状态码为200
        return Result.error(e.getMessage() != null ? e.getMessage() : "服务器内部错误");
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleValidationException(org.springframework.web.bind.MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        log.warn("参数校验失败: {}", message);
        return Result.error(message);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常", e);
        return Result.error("服务器内部错误");
    }

    /**
     * 处理其他所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleException(Exception e) {
        log.error("未捕获的异常", e);
        return Result.error("服务器内部错误");
    }

    private static String resolveNotLoginMessage(NotLoginException e) {
        return switch (e.getType()) {
            case NotLoginException.TOKEN_TIMEOUT -> "登录已过期，请重新登录";
            case NotLoginException.BE_REPLACED -> "您的账号已在其他设备登录";
            case NotLoginException.KICK_OUT -> "您已被强制下线，请重新登录";
            case NotLoginException.NOT_TOKEN -> "请先登录";
            case NotLoginException.INVALID_TOKEN -> "登录凭证无效，请重新登录";
            default -> "登录已失效，请重新登录";
        };
    }
}
