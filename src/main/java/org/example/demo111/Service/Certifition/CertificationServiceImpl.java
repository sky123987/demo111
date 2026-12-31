package org.example.demo111.Service.Certifition;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.example.demo111.Config.Certification.CheckCertificationEdit;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Mapper.CertificationMapper;
import org.example.demo111.Mapper.CertificateReminderTaskMapper;
import org.example.demo111.Mapper.NotificationMapper;
import org.example.demo111.Mapper.RenewalMapper;
import org.example.demo111.Pojo.Certificate.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificationServiceImpl implements CertificationService {
    // 续期申请和审批都不以证书是否过期作为条件；草稿、待首次审批、已作废等状态仍不可续期。
    private static final Set<String> RENEWABLE_STATUSES = Set.of("VALID", "EXPIRING", "EXPIRED");
    private static final String RENEWAL_STATUS_PENDING = "PENDING";
    private static final ZoneId REMINDER_ZONE = ZoneId.of("Asia/Shanghai");
    private static final LocalTime REMINDER_TIME = LocalTime.of(9, 0);
    private static final List<Integer> REMINDER_DAYS = List.of(30, 7);
    private final CertificationMapper certificationMapper;
    private final CheckCertificationEdit checkCertificationEdit;
    private final RenewalMapper renewalMapper;
    private final CertificateReminderTaskMapper certificateReminderTaskMapper;
    private final NotificationMapper notificationMapper;

    public PagePojo<CertificateDetailedPojo> getPage(PageVOPojo pageVOPojo){
        int pageSize = pageVOPojo.getSize()==null?10:pageVOPojo.getSize();
        int page = pageVOPojo.getPage()==null?1:pageVOPojo.getPage();
        PageHelper.startPage(page, pageSize);
        List<CertificateDetailedPojo> listAll=certificationMapper.getPage(pageVOPojo);
        long total = (listAll instanceof Page) ? ((Page<?>) listAll).getTotal() : listAll.size();
        return new PagePojo<>(listAll, total, page, pageSize);
    }

    @Override
    public CertificateDetailedPojo getCertificateById(String id) {
        PageVOPojo query = new PageVOPojo();
        query.setKeyWord(id);
        List<?> list = certificationMapper.getPage(query);
        if (list.isEmpty()) {
            throw new BizException(40400, "证书不存在");
        }
        CertificateDetailedPojo certificateDetailedPojo = (CertificateDetailedPojo) list.get(0);
        certificateDetailedPojo.setAttachments(certificationMapper.getCertificateById(id));
        return certificateDetailedPojo;
    }

    @Override
    public void addCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo) {
        int rows=certificationMapper.addCertification(addOrUpdateCertificationPojo);
        checkCertificationEdit.checkCertificationEdit(rows, addOrUpdateCertificationPojo);
    }

    @Override
    public void updateCertificate(AddOrUpdateCertificationPojo addOrUpdateCertificationPojo) {
        int rows=certificationMapper.updateCertification(addOrUpdateCertificationPojo);
        checkCertificationEdit.checkCertificationEdit(rows, addOrUpdateCertificationPojo);
    }

    @Override
    public void deleteCertificate(String id) {
        int rows=certificationMapper.deleteCertificateById(id);
        checkCertificationEdit.checkCertificationEdit(rows);
    }

    @Override
    public void submitCertificate(String id) {
        String status=certificationMapper.getStatus(id);
        if(status.equals("DRAFT")){
            int rows=certificationMapper.submitCertificate(id);
            checkCertificationEdit.checkCertificationEdit(rows);
        }
    }

    @Override
    @Transactional
    public void approveCertificate(String id) {
        long certificateId = parseId(id, "证书编号不合法");
        RenewalCertificatePojo certificate = renewalMapper.selectCertificateForUpdate(certificateId);
        if (certificate == null) {
            throw new BizException(40400, "证书不存在");
        }
        if ("PENDING".equals(certificate.getStatus())) {
            int rows=certificationMapper.approveCertificate(id);
            checkCertificationEdit.checkCertificationEdit(rows);
            createExpiryReminderTasks(certificateId, certificate.getExpireDate());
            createIssuedNotification(certificate, null);
        }
    }

    @Override
    public void rejectCertificate(String id) {
        String status=certificationMapper.getStatus(id);
        if(status.equals("PENDING")){
            int rows=certificationMapper.rejectCertificate(id);
            checkCertificationEdit.checkCertificationEdit(rows);
        }
    }

    @Override
    public void voidCertificate(String id) {
        String status=certificationMapper.getStatus(id);
        if(status.equals("VALID")){
            int rows=certificationMapper.voidCertificate(id);
            checkCertificationEdit.checkCertificationEdit(rows);
        }
    }

    @Override
    @Transactional
    public void renewalsCertificate(String id, RenewalsVOPojo renewalsVOPojo, Long applicantId) {
        if (renewalsVOPojo == null || renewalsVOPojo.getNewExpireDate() == null) {
            throw new BizException(40001, "续期到期日不能为空");
        }
        if (applicantId == null) {
            throw new BizException(40100, "未登录");
        }

        long certificateId = parseId(id, "证书编号不合法");//获得证书编号
        LocalDate newExpireDate = renewalsVOPojo.getNewExpireDate();
        if (!newExpireDate.isAfter(LocalDate.now())) {
            throw new BizException(40001, "续期后的到期日必须晚于今天");
        }

        // 锁住证书行，避免同一张证书被并发提交多个待审批的续期申请。
        RenewalCertificatePojo certificate = renewalMapper.selectCertificateForUpdate(certificateId);
        if (certificate == null) {
            throw new BizException(40400, "证书不存在");
        }
        if (certificate.getStatus() == null || !RENEWABLE_STATUSES.contains(certificate.getStatus())) {
            throw new BizException(40001, "当前证书状态不允许申请续期");
        }
        if (certificate.getCertNo() == null || certificate.getCertNo().isBlank()) {
            throw new BizException(40001, "当前证书没有证书编号，无法申请续期");
        }

        // 长期证书可能没有旧到期日；有旧到期日时才要求“新到期日更晚”。
        if (certificate.getExpireDate() != null && !newExpireDate.isAfter(certificate.getExpireDate())) {
            throw new BizException(40001, "续期后的到期日必须晚于原到期日");
        }
        // 申请续期不改变旧证书状态，旧证书在审批通过前仍然有效。
        if (renewalMapper.countPendingRenewal(certificateId) > 0) {
            throw new BizException(40001, "该证书已有待审批的续期申请");
        }

        String remark = renewalsVOPojo.getRemark();
        if (remark != null) {
            remark = remark.trim();
            if (remark.length() > 500) {
                throw new BizException(40001, "续期说明不能超过500个字符");
            }
            if (remark.isEmpty()) {
                remark = null;
            }
        }

        LocalDateTime now = LocalDateTime.now();
        RenewalsPojo renewal = new RenewalsPojo();
        renewal.setCertificateId(certificateId);
        renewal.setOldExpireDate(certificate.getExpireDate());
        renewal.setNewExpireDate(newExpireDate);
        renewal.setStatus(RENEWAL_STATUS_PENDING);
        renewal.setRemark(remark);
        renewal.setApplicantId(applicantId);
        renewal.setCreatedAt(now);
        int rows = renewalMapper.insertRenewal(renewal);
        if (rows != 1) {
            throw new BizException(50000, "申请续期失败，请重试");
        }
    }

    @Override
    @Transactional
    public void approveRenewal(String id, Long approverId) {
        if (approverId == null) {
            throw new BizException(40100, "未登录");
        }
        long renewalId = parseId(id, "续期申请编号不合法");//获得续期申请编号
        RenewalsPojo renewal = renewalMapper.selectRenewalForUpdate(renewalId);
        if (renewal == null) {
            throw new BizException(40400, "续期申请不存在");
        }
        if (!RENEWAL_STATUS_PENDING.equals(renewal.getStatus())) {
            throw new BizException(40001, "该续期申请已处理");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDate newExpireDate = renewal.getNewExpireDate();
        if (newExpireDate == null || !newExpireDate.isAfter(now.toLocalDate())) {
            throw new BizException(40001, "续期后的到期日已失效，请驳回该申请");
        }

        RenewalCertificatePojo oldCertificate =
                renewalMapper.selectCertificateForUpdate(renewal.getCertificateId());
        if (oldCertificate == null) {
            throw new BizException(40400, "原证书不存在");
        }
        if (oldCertificate.getStatus() == null
                || !RENEWABLE_STATUSES.contains(oldCertificate.getStatus())) {
            throw new BizException(40001, "当前证书状态不允许通过续期申请");
        }
        if (renewal.getCreatedAt() == null) {
            throw new BizException(40001, "续期申请缺少提交时间，无法生成新证书");
        }
        if (oldCertificate.getCertNo() == null || oldCertificate.getCertNo().isBlank()) {
            throw new BizException(40001, "原证书没有证书编号，无法生成新证书");
        }
        if (oldCertificate.getExpireDate() != null
                && !newExpireDate.isAfter(oldCertificate.getExpireDate())) {
            throw new BizException(40001, "续期后的到期日必须晚于原到期日");
        }
        // 旧证书尚未失效时，同一证书编号下不允许再出现另一张有效证书。
        if (!renewalMapper.selectOtherActiveCertificateIdsForUpdate(
                oldCertificate.getCertNo(), oldCertificate.getId()).isEmpty()) {
            throw new BizException(40001, "同一证书编号已存在其他有效证书，无法生成新证书");
        }

        // 旧证书立即失效：只改 status，不改 expire_date。
        int expiredRows = renewalMapper.expireCertificate(oldCertificate.getId(), now);
        if (expiredRows != 1) {
            throw new BizException(50000, "旧证书失效处理失败，请重试");
        }
        // 旧证书已经过期，它名下已经产生的签发/到期提醒通知一并删除；两者在同一事务中。
        int deletedNotifications = notificationMapper.deleteByCertificateId(oldCertificate.getId());
        log.info("旧证书已过期，删除其通知，certificateId={}，删除数量={}",
                oldCertificate.getId(), deletedNotifications);

        // 新证书沿用旧证书编号和其他基本信息；开始使用日期为提交续期申请的日期，
        // 结束日期为申请中提交的新到期日，均不使用审批通过当天。
        LocalDate newIssueDate = renewal.getCreatedAt().toLocalDate();
        RenewalCertificatePojo newCertificate = new RenewalCertificatePojo();
        newCertificate.setName(oldCertificate.getName());
        newCertificate.setCertNo(oldCertificate.getCertNo());
        newCertificate.setTypeId(oldCertificate.getTypeId());
        newCertificate.setHolderType(oldCertificate.getHolderType());
        newCertificate.setHolderId(oldCertificate.getHolderId());
        newCertificate.setIssueOrg(oldCertificate.getIssueOrg());
        newCertificate.setIssueDate(newIssueDate);
        newCertificate.setExpireDate(newExpireDate);
        newCertificate.setStatus("VALID");
        newCertificate.setRemark(oldCertificate.getRemark());
        newCertificate.setCreatedAt(now);
        newCertificate.setUpdatedAt(now);
        int insertedRows;
        try {
            insertedRows = renewalMapper.insertRenewedCertificate(newCertificate);
        } catch (DuplicateKeyException e) {
            // certificate.active_cert_no 唯一索引兜底：同一证书编号只能有一张有效证书。
            throw new BizException(40001, "同一证书编号已存在其他有效证书，无法生成新证书");
        }
        if (insertedRows != 1 || newCertificate.getId() == null) {
            throw new BizException(50000, "生成新证书失败，请重试");
        }

        int updatedRows = renewalMapper.approveRenewal(
                renewalId, approverId, now, newCertificate.getId());
        if (updatedRows != 1) {
            throw new BizException(50000, "更新续期申请失败，请重试");
        }
        createExpiryReminderTasks(newCertificate.getId(), newCertificate.getExpireDate());
        createIssuedNotification(newCertificate, renewal.getApplicantId());
    }

    @Override
    @Transactional
    public void rejectRenewal(String id, String reason, Long approverId) {
        if (approverId == null) {
            throw new BizException(40100, "未登录");
        }
        if (reason == null || reason.isBlank()) {
            throw new BizException(40001, "驳回原因不能为空");
        }
        String rejectReason = reason.trim();
        if (rejectReason.length() > 500) {
            throw new BizException(40001, "驳回原因不能超过500个字符");
        }

        long renewalId = parseId(id, "续期申请编号不合法");
        RenewalsPojo renewal = renewalMapper.selectRenewalForUpdate(renewalId);
        if (renewal == null) {
            throw new BizException(40400, "续期申请不存在");
        }
        if (!RENEWAL_STATUS_PENDING.equals(renewal.getStatus())) {
            throw new BizException(40001, "该续期申请已处理");
        }

        int updatedRows = renewalMapper.rejectRenewal(
                renewalId, approverId, LocalDateTime.now(), rejectReason);
        if (updatedRows != 1) {
            throw new BizException(50000, "驳回续期申请失败，请重试");
        }
    }

    @Override
    @Transactional
    public void cancelRenewal(Long id, String remark, Long applicantId) {
        if (applicantId == null) {
            throw new BizException(40100, "未登录");
        }
        if (id == null || id <= 0) {
            throw new BizException(40001, "续期申请编号不合法");
        }
        String cancelReason = remark == null ? null : remark.trim();
        if (cancelReason != null && cancelReason.length() > 500) {
            throw new BizException(40001, "撤销原因不能超过500个字符");
        }
        if (cancelReason != null && cancelReason.isEmpty()) {
            cancelReason = null;
        }

        RenewalsPojo renewal = renewalMapper.selectRenewalForUpdate(id);
        if (renewal == null) {
            throw new BizException(40400, "续期申请不存在");
        }
        if (!RENEWAL_STATUS_PENDING.equals(renewal.getStatus())) {
            throw new BizException(40001, "该续期申请已处理，不能撤销");
        }
        if (renewal.getApplicantId() == null || !renewal.getApplicantId().equals(applicantId)) {
            throw new BizException(40300, "只能撤销自己提交的续期申请");
        }

        // 按需求直接删除待审批的申请；已审批、已驳回的记录保留作为历史。
        int deletedRows = renewalMapper.deletePendingRenewal(id);
        if (deletedRows != 1) {
            throw new BizException(50000, "撤销续期申请失败，请重试");
        }
        log.info("已撤销续期申请，id={}，原因={}", id, cancelReason);
    }

    /**
     * 证书签发成功后，为该证书预生成 30 天、7 天两次到期提醒任务。
     * 提醒时间统一按 Asia/Shanghai 的 09:00 计算；已经错过的提醒不再补生成。
     */
    private void createExpiryReminderTasks(long certificateId, LocalDate expireDate) {
        if (expireDate == null) {
            return;
        }
        LocalDate today = LocalDate.now(REMINDER_ZONE);
        for (Integer days : REMINDER_DAYS) {
            LocalDate reminderDate = expireDate.minusDays(days);
            if (reminderDate.isBefore(today)) {
                continue;
            }
            String stage = days + "D";
            LocalDateTime availableAt = reminderDate.atTime(REMINDER_TIME);
            int inserted = certificateReminderTaskMapper.insertPendingTask(
                    certificateId, expireDate, stage, availableAt);
            if (inserted > 0) {
                log.info("已生成证书到期提醒任务，certificateId={}，expireDate={}，stage={}，availableAt={}",
                        certificateId, expireDate, stage, availableAt);
            }
        }
    }

    /**
     * 证书签发后，立即为当前持证人写一条“证书已成功签发”的应用内通知。
     * 同一张证书只用 CERT_ISSUED:{证书ID} 生成一次通知。
     * 通知写入和签发在同一个事务中；写通知失败会使本次签发回滚。
     */
    private void createIssuedNotification(RenewalCertificatePojo certificate, Long applicantId) {
        Long recipientId = resolveIssuedNotificationRecipient(certificate, applicantId);
        if (recipientId == null) {
            log.warn("证书已签发，但无法确定通知收件人，未生成签发通知，certificateId={}，holderType={}，holderId={}",
                    certificate.getId(), certificate.getHolderType(), certificate.getHolderId());
            return;
        }

        String name = certificate.getName() == null ? "未命名证书" : certificate.getName();
        String certNo = certificate.getCertNo() == null || certificate.getCertNo().isBlank()
                ? "" : "（证书编号：" + certificate.getCertNo() + "）";
        String expireText = certificate.getExpireDate() == null
                ? "长期有效" : "有效期至 " + certificate.getExpireDate();
        String content = "证书《" + name + "》" + certNo + "已成功签发，" + expireText + "。";

        int inserted = notificationMapper.insertNotificationWithBizKey(
                recipientId, "证书签发成功", content, "SYSTEM",
                "CERT_ISSUED:" + certificate.getId(), 0, LocalDateTime.now());
        if (inserted > 0) {
            log.info("证书签发通知已生成，certificateId={}，recipientId={}",
                    certificate.getId(), recipientId);
        } else {
            log.info("证书签发通知已存在，跳过重复生成，certificateId={}", certificate.getId());
        }
    }

    /**
     * 确定签发通知的收件人（sys_user.id）：
     * PERSON -> 证书持有人本人；
     * DEPT   -> 续期看申请人 applicant_id；首次签发看该部门的在职部门负责人；
     * COMPANY 没有公司表，续期时发给申请人，首次签发没有可查的申请人。
     */
    private Long resolveIssuedNotificationRecipient(RenewalCertificatePojo certificate, Long applicantId) {
        if (certificate == null || certificate.getHolderType() == null) {
            return null;
        }
        String holderType = certificate.getHolderType().trim();
        if ("PERSON".equalsIgnoreCase(holderType)) {
            return certificate.getHolderId();
        }
        if ("DEPT".equalsIgnoreCase(holderType)) {
            if (applicantId != null) {
                return applicantId;
            }
            if (certificate.getHolderId() != null) {
                return notificationMapper.selectActiveDeptManagerId(certificate.getHolderId());
            }
            return null;
        }
        if ("COMPANY".equalsIgnoreCase(holderType)) {
            return applicantId;
        }
        return null;
    }

    private long parseId(String id, String errorMessage) {// 解析 id，如果 id 不合法则抛出 BizException
        if (id == null) {
            throw new BizException(40001, errorMessage);
        }
        try {
            long value = Long.parseLong(id);
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BizException(40001, errorMessage);
        }
    }
}
