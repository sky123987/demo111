package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificationAttachmentPojo {
    private Integer id;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String scanStatus;
    private String uploadedAt;

}
//    {
//      "id": 1,
//      "fileName": "营业执照.pdf",
//      "fileSize": 102400,
//      "contentType": "application/pdf",
//      "scanStatus": "PASS",
//      "uploadedAt": "2026-12-22 10:05:00"
//    }