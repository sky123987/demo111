package org.example.demo111.Service.OSS;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface OSSService {
    /**
     * 上传文件，返回该对象在 OSS 中的完整 URL。
     */
    String upload(MultipartFile file, String objectKey) throws IOException;

    /**
     * 从完整 URL（或 objectKey）中取出 objectKey。
     */
    String objectKeyFromUrl(String url);

    void delete(String objectKey);
}
