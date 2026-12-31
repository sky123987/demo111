package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.demo111.Pojo.Certificate.*;

import java.util.List;
@Mapper
public interface CertificationMapper {
    public List<CertificateDetailedPojo> getPage(PageVOPojo pageVOPojo);

    CertificationAttachmentPojo getCertificateById(String id);

    int addCertification(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo);

    int updateCertification(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo);

    int deleteCertificateById(String id);
    @Select("SELECT status FROM certificate WHERE id = #{id}")
    String getStatus(String id);
    @Update("UPDATE certificate SET status = 'PENDING' WHERE id = #{id}")
    int submitCertificate(String id);
    @Update("UPDATE certificate SET status = 'VALID' WHERE id = #{id}")
    int approveCertificate(String id);
    @Update("UPDATE certificate SET status = 'DRAFT' WHERE id = #{id}")
    int rejectCertificate(String id);
    @Update("UPDATE certificate SET status = 'VOID' WHERE id = #{id}")
    int voidCertificate(String id);

}
