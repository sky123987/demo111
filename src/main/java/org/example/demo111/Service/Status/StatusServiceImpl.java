package org.example.demo111.Service.Status;

import org.example.demo111.Mapper.StatusMapper;
import org.example.demo111.Pojo.Certificate.CertificateDetailedPojo;
import org.example.demo111.Pojo.Certificate.PagePojo;
import org.example.demo111.Pojo.Certificate.PageVOPojo;
import org.example.demo111.Pojo.Status.StatusPojo;

import java.time.LocalDate;
import java.util.List;

public class StatusServiceImpl implements StatusService{
    private StatusMapper statusMapper;
    private static final int TIME_EXPIRE = 30;
    private PagePojo pagePojo;
    private static final int PAGE_SIZE = 10;
    private static final int PAGE=1;
    @Override
    public StatusPojo getOverView() {
        return statusMapper.getOverView();
    }

    @Override
    public PagePojo<CertificateDetailedPojo> getExpiring(PageVOPojo pageVOPojo) {
        int expiringDays, page, size;
        if(pageVOPojo.getExpiringDays() == null) {
            pageVOPojo.setExpiringDays(TIME_EXPIRE);
            expiringDays = TIME_EXPIRE;
        }else{
            expiringDays = pageVOPojo.getExpiringDays();
        }
        if(pageVOPojo.getPage() == null) {
            pageVOPojo.setPage(PAGE);
            page = PAGE;
        }else{
            page = pageVOPojo.getPage();
        }
        if(pageVOPojo.getSize() == null) {
            pageVOPojo.setSize(PAGE_SIZE);
            size = PAGE_SIZE;
        }else{
            size = pageVOPojo.getSize();
        }
        LocalDate now=LocalDate.now();
        LocalDate expire=now.plusDays(expiringDays);
        List<CertificateDetailedPojo> list = statusMapper.getExpiring(now, expire);
        pagePojo.setList(list);
        pagePojo.setPage(page);
        pagePojo.setSize(size);
        pagePojo.setTotal((long) list.size());
        return pagePojo;

    }
}
