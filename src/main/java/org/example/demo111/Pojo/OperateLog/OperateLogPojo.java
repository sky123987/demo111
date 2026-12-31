package org.example.demo111.Pojo.OperateLog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperateLogPojo {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String operation;
    private String description;
    private String requestUrl;
    private String requestMethod;
    private String classMethod;
    private String params;
    private String clientIp;
    private Integer status;//0:失败 1:成功
    private String errorMsg;
    private Long costTime;
    private LocalDateTime createTime;
}
