package org.example.demo111.Service.OperateLog;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.example.demo111.Mapper.OperateLogMapper;
import org.example.demo111.Pojo.Certificate.PagePojo;
import org.example.demo111.Pojo.OperateLog.OperateLogPojo;
import org.example.demo111.Pojo.OperateLog.OperateLogVOPojo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperateLogServiceImpl implements OperateLogService{
    private OperateLogMapper operateLogMapper;
    //读取日志
    @Override
    public PagePojo<OperateLogPojo> getLogs(OperateLogVOPojo operateLogVOPojo) {
        int pageSize = operateLogVOPojo.getSize() == null ? 10 : operateLogVOPojo.getSize();
        int pageNum = operateLogVOPojo.getPage() == null ? 1 : operateLogVOPojo.getPage();
        PageHelper.startPage(pageNum, pageSize);
        List<OperateLogPojo> list = operateLogMapper.getLogs(operateLogVOPojo);
        long total = (list instanceof Page) ? ((Page<?>) list).getTotal() : list.size();
        return new PagePojo<>(list, total, pageNum, pageSize);
    }


}
