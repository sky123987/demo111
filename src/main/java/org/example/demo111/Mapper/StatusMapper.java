package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.demo111.Pojo.Certificate.CertificateDetailedPojo;
import org.example.demo111.Pojo.Status.StatusPojo;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatusMapper {
    @Select("SELECT status, COUNT(*) FROM certification GROUP BY status")
    StatusPojo getOverView();

    List<CertificateDetailedPojo> getExpiring(LocalDate now, LocalDate expire);
}
