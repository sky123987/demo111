package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.demo111.Pojo.Certificate.RenewalCertificatePojo;
import org.example.demo111.Pojo.Certificate.RenewalsPojo;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface RenewalMapper {/** 凭证续期Mapper */

    @Select("SELECT id, name, cert_no, type_id, holder_type, holder_id, issue_org, issue_date, expire_date, " +
            "status, remark FROM certificate WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    RenewalCertificatePojo selectCertificateForUpdate(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM certificate_renewal " +
            "WHERE certificate_id = #{certificateId} AND status = 'PENDING'")
    int countPendingRenewal(@Param("certificateId") Long certificateId);

    @Insert("INSERT INTO certificate_renewal " +
            "(certificate_id, old_expire_date, new_expire_date, status, remark, applicant_id, created_at) " +
            "VALUES (#{certificateId}, #{oldExpireDate}, #{newExpireDate}, #{status}, #{remark}, #{applicantId}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRenewal(RenewalsPojo renewal);

    @Select("SELECT id, certificate_id, old_expire_date, new_expire_date, status, remark, applicant_id, " +
            "approver_id, created_at, approved_at, new_certificate_id, reject_reason " +
            "FROM certificate_renewal WHERE id = #{id} FOR UPDATE")
    RenewalsPojo selectRenewalForUpdate(@Param("id") Long id);

    @Select("SELECT id FROM certificate WHERE cert_no = #{certNo} AND id <> #{excludeId} " +
            "AND deleted = 0 AND status IN ('VALID', 'EXPIRING') FOR UPDATE")
    List<Long> selectOtherActiveCertificateIdsForUpdate(@Param("certNo") String certNo,
                                                        @Param("excludeId") Long excludeId);

    @Update("UPDATE certificate SET status = 'EXPIRED', updated_at = #{updatedAt} " +
            "WHERE id = #{id} AND deleted = 0 AND status IN ('VALID', 'EXPIRING', 'EXPIRED')")
    int expireCertificate(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);

    @Insert("INSERT INTO certificate " +
            "(name, cert_no, type_id, holder_type, holder_id, issue_org, issue_date, expire_date, " +
            "status, remark, deleted, created_at, updated_at) " +
            "VALUES (#{name}, #{certNo}, #{typeId}, #{holderType}, #{holderId}, #{issueOrg}, #{issueDate}, " +
            "#{expireDate}, 'VALID', #{remark}, 0, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRenewedCertificate(RenewalCertificatePojo certificate);

    @Update("UPDATE certificate_renewal SET status = 'APPROVED', approver_id = #{approverId}, " +
            "approved_at = #{approvedAt}, new_certificate_id = #{newCertificateId} " +
            "WHERE id = #{id} AND status = 'PENDING'")
    int approveRenewal(@Param("id") Long id, @Param("approverId") Long approverId,
                       @Param("approvedAt") LocalDateTime approvedAt,
                       @Param("newCertificateId") Long newCertificateId);

    @Update("UPDATE certificate_renewal SET status = 'REJECTED', approver_id = #{approverId}, " +
            "approved_at = #{approvedAt}, reject_reason = #{rejectReason} " +
            "WHERE id = #{id} AND status = 'PENDING'")
    int rejectRenewal(@Param("id") Long id, @Param("approverId") Long approverId,
                      @Param("approvedAt") LocalDateTime approvedAt,
                      @Param("rejectReason") String rejectReason);

    @Delete("DELETE FROM certificate_renewal WHERE id = #{id} AND status = 'PENDING'")
    int deletePendingRenewal(@Param("id") Long id);
}
