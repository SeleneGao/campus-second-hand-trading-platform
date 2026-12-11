package cn.kmbeast.config;

import cn.kmbeast.pojo.api.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ApiResult<String> handleException(Exception e, HttpServletRequest request) {
        log.error("请求异常: {} {}", request.getMethod(), request.getRequestURI(), e);
        return ApiResult.error("服务器内部错误: " + e.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    public ApiResult<String> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        log.error("空指针异常: {} {}", request.getMethod(), request.getRequestURI(), e);
        return ApiResult.error("身份认证异常，请先登录");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResult<String> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.error("参数异常: {} {}", request.getMethod(), request.getRequestURI(), e);
        return ApiResult.error("参数错误: " + e.getMessage());
    }
}
