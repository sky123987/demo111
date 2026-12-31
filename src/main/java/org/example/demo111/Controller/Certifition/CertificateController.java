package org.example.demo111.Controller.Certifition;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Config.Note.OperationLog;
import org.example.demo111.Pojo.Attachment.AttachmentPojo;
import org.example.demo111.Pojo.Certificate.*;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.Certifition.CertificationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CertificateController {
    private final CertificationService certificationService;
    @GetMapping("/api/certificates")
    public ResultPojo getCertifications(PageVOPojo pageVOPojo){
        log.info("分页查询证书信息");

        PagePojo<CertificateDetailedPojo> page = certificationService.getPage(pageVOPojo);
        return ResultPojo.success(page);
    }
    @GetMapping("/api/certificates/{id}")
    public ResultPojo getCertificateById(String id){
        log.info("查询证书信息");
        CertificateDetailedPojo certificate = certificationService.getCertificateById(id);
        return ResultPojo.success(certificate);
    }
    @OperationLog(module = "证书管理", operation = "新增证书", description = "新增一张证书")
    @PostMapping("/api/certificates")
    public ResultPojo addCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo){
        log.info("添加证书信息");
        certificationService.addCertificate(addOrUpdateCertificationPojo);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "修改证书", description = "修改证书信息")
    @PutMapping("/api/certificates/{id}")
    public ResultPojo updateCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo){
        log.info("修改证书信息");
        certificationService.updateCertificate(addOrUpdateCertificationPojo);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "删除证书", description = "删除证书信息")
    @DeleteMapping("/api/certificates/{id}")
    public ResultPojo deleteCertificate(String id){
        log.info("删除证书信息");
        certificationService.deleteCertificate(id);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "提交证书", description = "提交证书审批")
    @PostMapping("/api/certificates/{id}/submit")
    public ResultPojo submitCertificate(String id){
        log.info("提交证书信息");
        certificationService.submitCertificate(id);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "审批通过证书", description = "证书审批通过", saveParams = false)
    @PostMapping("/api/certificates/{id}/approve")
    public ResultPojo approveCertificate(@PathVariable String id,String comment){
        log.info("证书审批：{}", comment);
        certificationService.approveCertificate(id);
        return ResultPojo.success();
    }
    @OperationLog(module = "证书管理", operation = "驳回证书", description = "证书审批驳回", saveParams = false)
    @PostMapping("/api/certificates/{id}/reject")
    public ResultPojo rejectCertificate(@PathVariable String id,String reason){
        log.info("证书被拒，原因：{}", reason);
        certificationService.rejectCertificate(id);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "作废证书", description = "作废证书", saveParams = false)
    @PostMapping("/api/certificates/{id}/void")
    public ResultPojo voidCertificate(String id,String reason){
        log.info("证书作废：{}", reason);
        certificationService.voidCertificate(id);
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "申请续期", description = "申请证书续期")
    @PostMapping("/api/certificates/{id}/renewals")//申请续期
    public ResultPojo renewalsCertificate(@PathVariable String id,
                                          @RequestBody RenewalsVOPojo renewalsVOPojo,
                                          HttpServletRequest request){
        log.info("申请证书续期，原因：{}", renewalsVOPojo.getRemark());
        certificationService.renewalsCertificate(id, renewalsVOPojo, currentUserId(request));
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "审批通过续期", description = "续期申请审批通过", saveParams = false)
    @PostMapping("/api/renewals/{id}/approve")//续期申请通过
    public ResultPojo approveRenewal(@PathVariable String id, HttpServletRequest request) {
        log.info("续期审批通过，续期记录：{}", id);
        certificationService.approveRenewal(id, currentUserId(request));
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "驳回续期", description = "续期申请审批驳回")
    @PostMapping("/api/renewals/{id}/reject")//续期申请驳回
    public ResultPojo rejectRenewal(@PathVariable String id,
                                    @RequestBody RenewalRejectVOPojo renewalRejectVOPojo,
                                    HttpServletRequest request) {
        String reason = renewalRejectVOPojo == null ? null : renewalRejectVOPojo.getReason();
        log.info("续期审批驳回，续期记录：{}，原因：{}", id, reason);
        certificationService.rejectRenewal(id, reason, currentUserId(request));
        return ResultPojo.success();
    }

    @OperationLog(module = "证书管理", operation = "撤销续期申请", description = "申请人撤销待审批的续期申请")
    @PostMapping("/api/renewals/cancel")//申请人撤销待审批的续期申请
    public ResultPojo cancelRenewal(@RequestBody(required = false) RenewalCancelVOPojo renewalCancelVOPojo,
                                    HttpServletRequest request) {
        Long id = renewalCancelVOPojo == null ? null : renewalCancelVOPojo.getId();
        String remark = renewalCancelVOPojo == null ? null : renewalCancelVOPojo.getRemark();
        log.info("撤销续期申请，续期记录：{}，原因：{}", id, remark);
        certificationService.cancelRenewal(id, remark, currentUserId(request));
        return ResultPojo.success();
    }

    private Long currentUserId(HttpServletRequest request) {//获取当前用户id
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new BizException(40100, "未登录");
        }
        try {
            return Long.valueOf(userId.toString());
        } catch (NumberFormatException e) {
            throw new BizException(40100, "登录用户信息无效");
        }
    }
    
}
