package org.example.demo111.Controller.Certifition;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.GetObjectRequest;
import com.aliyun.sdk.service.oss2.models.GetObjectResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Config.Note.OperationLog;
import org.example.demo111.Mapper.AttachmentMapper;
import org.example.demo111.Pojo.Attachment.AttachmentPojo;
import org.example.demo111.Pojo.Attachment.UploadResult;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.Attachment.AttachService;
import org.example.demo111.Service.OSS.OSSService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
public class AttachmentController {
    private final AttachService attachService;
    private final AttachmentMapper attachmentMapper;
    private final OSSClient ossClient;
    private final OSSService ossService;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName; // OSS 桶名

    @OperationLog(module = "附件管理", operation = "上传附件", description = "上传证书附件", saveParams = false)
    @PostMapping("/api/certificates/{id}/attachments")
    public ResultPojo uploadAttachment(@PathVariable String id,
                                       @RequestParam("file") List<MultipartFile> file,
                                       HttpServletRequest request) {
        log.info("上传附件");
        Object userIdAttr = request.getAttribute("userId");
        Long userId = userIdAttr == null ? null : Long.valueOf(userIdAttr.toString());
        UploadResult uploadResult = attachService.uploadAttachment(id, file, userId);
        return ResultPojo.success(uploadResult);
    }

    @OperationLog(module = "附件管理", operation = "下载附件", description = "下载证书附件", saveParams = false)
    @GetMapping("/api/attachments/{id}/download")
    public void downloadAttachment(@PathVariable Long id, HttpServletResponse response) throws Exception {
        AttachmentPojo attachmentPojo = attachmentMapper.selectById(id);
        if (attachmentPojo == null) {
            throw new BizException(40400, "附件不存在");
        }
        String objectKey = ossService.objectKeyFromUrl(attachmentPojo.getUrl());
        GetObjectRequest req = GetObjectRequest.newBuilder()
                .bucket(bucketName)
                .key(objectKey)
                .build();
        try (GetObjectResult r = ossClient.getObject(req);
             InputStream in = r.body()) {
            // 设置响应头
            response.setContentType(attachmentPojo.getContentType());
            response.setContentLengthLong(attachmentPojo.getFileSize());
            String encoded = URLEncoder.encode(attachmentPojo.getFileName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            response.setHeader("Content-Disposition",
                    "attachment; filename*=UTF-8''" + encoded);

            // OSS 的流直接转给浏览器，不在内存里攒整个文件
            in.transferTo(response.getOutputStream());
        }
    }
    @OperationLog(module = "附件管理", operation = "删除附件", description = "删除证书附件")
    @DeleteMapping("/api/attachments/{id}")
    public ResultPojo deleteAttachment(@PathVariable Long id) {
        log.info("删除附件");
        attachService.deleteAttachment(id);
        return ResultPojo.success();
    }
}
