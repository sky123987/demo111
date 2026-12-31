package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateDetailedPojo {
    private Integer id;
    private String name;
    private String certNo;
    private Integer typeId;
    private String typeName;
    private String holderType;
    private Long holderId;
    private String holderName;
    private String issueOrg;
    private Date issueDate;
    private Date expireDate;
    private String status;
    private Integer daysToExpire;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private CertificationAttachmentPojo attachments;
}
