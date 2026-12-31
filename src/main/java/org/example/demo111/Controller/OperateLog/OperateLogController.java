package org.example.demo111.Controller.OperateLog;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Pojo.OperateLog.OperateLogVOPojo;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.OperateLog.OperateLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class OperateLogController {
    private OperateLogService operateLogService;
    @GetMapping("/api/audit-logs")
    public ResultPojo getLogs(OperateLogVOPojo operateLogVOPojo){
        return ResultPojo.success(operateLogService.getLogs(operateLogVOPojo));
    }
}
