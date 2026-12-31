package org.example.demo111.Service.Certifition;

import org.example.demo111.Pojo.Certificate.*;

public interface CertificationService {
    public PagePojo<CertificateDetailedPojo> getPage(PageVOPojo pageVOPojo);

    CertificateDetailedPojo getCertificateById(String id);

    void addCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo);

    void updateCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo);

    void deleteCertificate(String id);

    void submitCertificate(String id);

    void approveCertificate(String id);

    void rejectCertificate(String id);

    void voidCertificate(String id);

    void renewalsCertificate(String id, RenewalsVOPojo renewalsPojo, Long applicantId);//申请续期

    void approveRenewal(String id, Long approverId);//续期审批通过

    void rejectRenewal(String id, String reason, Long approverId);//续期审批驳回

    void cancelRenewal(Long id, String remark, Long applicantId);//申请人撤销待审批的续期申请
}
