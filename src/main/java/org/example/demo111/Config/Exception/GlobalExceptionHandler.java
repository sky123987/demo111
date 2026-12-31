package org.example.demo111.Config.Exception;

import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Pojo.ResultPojo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResultPojo exceptionHandler(Exception e) {
        log.error("未处理异常", e);                                  // ← 传 e 打全栈
        return ResultPojo.error("服务器内部错误，请稍后重试");       // ← 不暴露内部信息
    }
    @ExceptionHandler(ExpiredJwtException.class)
    public ResultPojo handleExpiredJwtException(ExpiredJwtException e) {
        return ResultPojo.error("登录已过期，请重新登录");
    }
    public ResultPojo handleDuplicateKeyException(DuplicateKeyException e) {
        return ResultPojo.error("数据已存在，请勿重复添加");
    }
    @ExceptionHandler(BizException.class)
    public Map<String, Object> handleBizException(BizException e) {
        return Map.of(
                "code", e.getCode(),
                "message", e.getMessage(),
                "data", null
        );
    }
}
