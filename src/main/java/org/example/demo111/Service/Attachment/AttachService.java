package org.example.demo111.Service.Attachment;

import org.example.demo111.Pojo.Attachment.UploadResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachService {
    UploadResult uploadAttachment(String id, List<MultipartFile> files, Long userId);

    void deleteAttachment(Long id);
}
