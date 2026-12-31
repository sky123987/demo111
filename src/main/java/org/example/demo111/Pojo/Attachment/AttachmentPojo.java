package org.example.demo111.Pojo.Attachment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentPojo {
    private Long id;
    private Long certificateId;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String url;          // 完整 OSS URL，对应数据库的 file_path
    private String scanStatus;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;
}
