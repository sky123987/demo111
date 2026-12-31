package org.example.demo111.Pojo.Certificate;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 续期申请、审批时加锁查询到的证书快照。
 */
@Data
public class RenewalCertificatePojo {
    private Long id;
    private String name;
    private String certNo;
    private Long typeId;
    private String holderType;
    private Long holderId;
    private String issueOrg;
    private LocalDate issueDate;
    private LocalDate expireDate;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
