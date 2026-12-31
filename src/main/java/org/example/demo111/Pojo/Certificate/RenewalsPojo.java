package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenewalsPojo {
    private Long id;
    private Long certificateId;
    private LocalDate oldExpireDate;
    private LocalDate newExpireDate;
    private String status;
    private String remark;
    private Long applicantId;
    private Long approverId;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private Long newCertificateId;
    private String rejectReason;
}
