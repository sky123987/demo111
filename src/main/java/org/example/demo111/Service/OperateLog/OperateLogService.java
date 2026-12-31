package org.example.demo111.Service.OperateLog;

import org.example.demo111.Pojo.Certificate.PagePojo;
import org.example.demo111.Pojo.OperateLog.OperateLogPojo;
import org.example.demo111.Pojo.OperateLog.OperateLogVOPojo;

public interface OperateLogService {

    PagePojo<OperateLogPojo> getLogs(OperateLogVOPojo operateLogVOPojo);
}
