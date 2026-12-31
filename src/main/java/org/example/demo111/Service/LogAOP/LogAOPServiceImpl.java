package org.example.demo111.Service.LogAOP;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.demo111.Config.Filter.LoginFilter;
import org.example.demo111.Config.GetIp.GetIpUtils;
import org.example.demo111.Config.Note.OperationLog;
import org.example.demo111.Mapper.OperateLogMapper;
import org.example.demo111.Pojo.OperateLog.OperateLogPojo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LogAOPServiceImpl {
    private final OperateLogMapper operateLogMapper;
    private final ObjectMapper objectMapper;//JSON工具

    public LogAOPServiceImpl(OperateLogMapper operateLogMapper, ObjectMapper objectMapper) {
        this.operateLogMapper = operateLogMapper;
        this.objectMapper = objectMapper;
    }
    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start=System.currentTimeMillis();//记录开始时间
        OperateLogPojo operateLogPojo = new OperateLogPojo();
        operateLogPojo.setModule(operationLog.module());
        operateLogPojo.setOperation(operationLog.operation());
        operateLogPojo.setDescription(operationLog.description());
        operateLogPojo.setCreateTime(LocalDateTime.now());

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request=attributes!=null?attributes.getRequest():null;

        if(request!=null){
            operateLogPojo.setRequestUrl(request.getRequestURI());
            operateLogPojo.setRequestMethod(request.getMethod());

            String ip= GetIpUtils.getClientIp(request);
            operateLogPojo.setClientIp(ip);
            operateLogPojo.setClassMethod(joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
        }
        if(operationLog.saveParams()){
            operateLogPojo.setParams(safeParamsJSON(joinPoint.getArgs()));
        }
        operateLogPojo.setUserId(getCurrentUserId());
        operateLogPojo.setUsername(getCurrentUserName());
        try{
            Object result = joinPoint.proceed();//执行方法
            operateLogPojo.setStatus(1);//0代表失败，1代表成功
            return result;
        }catch (Throwable e){
            operateLogPojo.setStatus(0);//0代表失败，1代表成功
            operateLogPojo.setErrorMsg(e.getMessage());
            throw e;
        }finally {
            operateLogPojo.setCostTime(System.currentTimeMillis() - start);
            try{
                operateLogMapper.insert(operateLogPojo);
            }catch (Exception e){
                log.error("保存日志失败",e);
            }
        }
    }
    /**
     * 安全的将参数转换为JSON字符串，避免敏感信息泄露
     * @param obj 参数
     * @return JSON字符串
     */
    public String safeParamsJSON(Object[] obj) {
        try{
            Object[] filter= Arrays.stream(obj)
                    .filter(a->a != null
                        &&a instanceof HttpServletRequest request
                        &&a instanceof HttpServletResponse response)
                    .toArray();
            String json=objectMapper.writeValueAsString(filter);
            json = json.replaceAll("(?i)(\"(?:password|pwd|token)\"\\s*:\\s*\")[^\"]*(\")", "$1***$2");
            return truncate(json, 5000);
        }catch (Exception e){
            log.error("参数JSON转换失败",e);
            return "参数JSON转换失败";
        }
    }
    /**
     * 截断字符串
     * @param s 字符串
     * @param max 最大长度
     * @return 截断后的字符串
     */
    private String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    public Long getCurrentUserId() {
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        Long userId=null;
        if(authentication!=null&&authentication.getPrincipal() instanceof Long id){
            userId=id;

        }
        return userId;
    }
    /**
     * 获取当前用户名
     * @return 用户名
     */
    public String getCurrentUserName(){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        String userName=null;
        if(authentication!=null&&authentication.getPrincipal() instanceof String name){
            userName=authentication.getName();
        }
        return userName;
    }
}
