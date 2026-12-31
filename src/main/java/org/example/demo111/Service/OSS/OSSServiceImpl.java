package org.example.demo111.Service.OSS;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.OSS.OssUrlUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
public class OSSServiceImpl implements OSSService {
    private final OSSClient ossClient;
    private final String bucketName;
    private final String endpoint;

    public OSSServiceImpl(OSSClient ossClient,
                          @Value("${aliyun.oss.bucket-name}") String bucketName,
                          @Value("${aliyun.oss.endpoint}") String endpoint) {
        this.ossClient = ossClient;
        this.bucketName = bucketName;
        this.endpoint = endpoint;
    }

    @Override
    public String upload(MultipartFile file, String objectKey) throws IOException {
        try (InputStream in = file.getInputStream()) {
            PutObjectRequest request = PutObjectRequest.newBuilder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .body(BinaryData.fromStream(in, file.getSize()))
                    .contentLength((int) file.getSize())
                    .contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                    .build();
            PutObjectResult result = ossClient.putObject(request);
            log.info("OSS 上传成功: objectKey={}, eTag={}, requestId={}",
                    objectKey, result.eTag(), result.requestId());
        }
        return OssUrlUtils.buildUrl(endpoint, bucketName, objectKey);
    }

    @Override
    public String objectKeyFromUrl(String url) {
        return OssUrlUtils.extractObjectKey(url);
    }

    @Override
    public void delete(String objectKey) {
        DeleteObjectRequest request = DeleteObjectRequest.newBuilder()
                .bucket(bucketName)
                .key(objectKey)
                .build();
        ossClient.deleteObject(request);
        log.info("OSS 删除成功: objectKey={}", objectKey);
    }
}
