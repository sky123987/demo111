package org.example.demo111.Service.Attachment;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Config.FileType.DistinguishFileType;
import org.example.demo111.Mapper.AttachmentMapper;
import org.example.demo111.Pojo.Attachment.AttachmentPojo;
import org.example.demo111.Pojo.Attachment.UploadFailed;
import org.example.demo111.Pojo.Attachment.UploadResult;
import org.example.demo111.Pojo.Attachment.UploadSuccess;
import org.example.demo111.Service.OSS.OSSService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class AttachmentServiceImpl implements AttachService {
    private static final Set<String> ALLOW_FILE_TYPE = Set.of("pdf", "jpg", "jpeg", "png");
    private static final long MAX_SIZE = 1024 * 1024 * 10L;
    private static final String SCAN_STATUS_PENDING = "PENDING";
    private AttachmentPojo attachmentPojo;
    private final OSSService ossService;
    private final DistinguishFileType distinguishFileType;
    private final AttachmentMapper attachmentMapper;

    public AttachmentServiceImpl(OSSService ossService,
                                 DistinguishFileType distinguishFileType,
                                 AttachmentMapper attachmentMapper) {
        this.ossService = ossService;
        this.distinguishFileType = distinguishFileType;
        this.attachmentMapper = attachmentMapper;
    }

    @Override
    public UploadResult uploadAttachment(String id, List<MultipartFile> files, Long userId) {
        if (files == null || files.isEmpty()) {
            throw new BizException(40001, "上传文件不能为空");
        }
        long certificateId;
        try {
            certificateId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            throw new BizException(40001, "证书编号不合法");
        }

        UploadResult uploadResult = new UploadResult();
        uploadResult.setTotal(files.size());
        for (int i = 0; i < files.size(); i++) {
            int count;
            count = attachmentMapper.countNum(certificateId);
            if(count>5){
                throw new BizException(40004, "每个证书最多上传5个附件");
            }
            MultipartFile file = files.get(i);
            String fileName = file.getOriginalFilename();
            if (fileName == null || fileName.isBlank()) {
                fileName = "未命名文件";
            }
            String objectKey = null;
            try {
                if (file.isEmpty()) {
                    throw new BizException(40001, "文件内容为空");
                }
                if (file.getSize() > MAX_SIZE) {
                    throw new BizException(40003, "文件大小超出限制");
                }
                String contentType = distinguishFileType.detectByTika(file);
                String extend = contentType.substring(contentType.lastIndexOf("/") + 1).toLowerCase();
                if (!ALLOW_FILE_TYPE.contains(extend)) {
                    throw new BizException(40002, "不允许上传的文件类型");
                }

                objectKey = "certificate/" + certificateId + "/" + UUID.randomUUID() + "." + extend;
                String url = ossService.upload(file, objectKey);

                AttachmentPojo attachment = new AttachmentPojo();
                attachment.setCertificateId(certificateId);
                attachment.setFileName(fileName);
                attachment.setFileSize(file.getSize());
                attachment.setContentType(contentType);
                attachment.setUrl(url);
                attachment.setScanStatus(SCAN_STATUS_PENDING);
                attachment.setUploadedBy(userId);
                attachment.setUploadedAt(LocalDateTime.now());
                attachmentMapper.insert(attachment);

                uploadResult.setSuccessCount(uploadResult.getSuccessCount() + 1);
                uploadResult.getSuccessList().add(new UploadSuccess(
                        i, fileName, attachment.getId(), file.getSize(), SCAN_STATUS_PENDING));
                log.info("附件上传成功: attachmentId={}, objectKey={}", attachment.getId(), objectKey);
            } catch (BizException e) {
                addFailed(uploadResult, i, fileName, e.getCode(), e.getMessage());
                log.warn("附件上传失败: fileName={}, reason={}", fileName, e.getMessage());
            } catch (Exception e) {
                addFailed(uploadResult, i, fileName, 50000, "上传失败");
                log.error("附件上传异常: fileName={}, objectKey={}", fileName, objectKey, e);
            }
        }
        uploadResult.setPartialSuccess(
                uploadResult.getSuccessCount() > 0 && uploadResult.getFailCount() > 0);
        return uploadResult;
    }

    @Override
    public void deleteAttachment(Long id) {
        attachmentMapper.deleteById(id);
        String Url = attachmentMapper.selectById(id).getUrl();
        String objectKey = ossService.objectKeyFromUrl(Url);
        ossService.delete(objectKey);
    }

    private void addFailed(UploadResult uploadResult, int index, String fileName,
                           int errorCode, String errorMessage) {
        uploadResult.setFailCount(uploadResult.getFailCount() + 1);
        uploadResult.getFailList().add(new UploadFailed(index, fileName, errorCode, errorMessage));
    }
}
