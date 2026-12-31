package org.example.demo111.Service.Schedule.CheckExpiring;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Mapper.CertificateReminderTaskMapper;
import org.example.demo111.Mapper.CheckExpiringMapper;
import org.example.demo111.Mapper.NotificationMapper;
import org.example.demo111.Pojo.Certificate.RenewalCertificatePojo;
import org.example.demo111.Pojo.Schedule.CheckExpiringPojo;
import org.example.demo111.Task.EmailAsync;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
/**
 * 每十秒执行一次，负责领取到期提醒任务并处理
 * 到期提醒任务处理服务实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CheckExpiringServiceImpl implements CheckExpiringService {
    // 可提醒的证书状态集合
    private static final Set<String> REMINDABLE_STATUSES = Set.of("VALID", "EXPIRING");
    private static final int LEASE_MINUTES = 5;// 租约时长，单位为分钟

    private final CheckExpiringMapper checkExpiringMapper;
    private final CertificateReminderTaskMapper certificateReminderTaskMapper;
    private final NotificationMapper notificationMapper;
    private final PlatformTransactionManager transactionManager;
    private final EmailAsync emailAsync;

    @Value("${app.reminder.batch-size:100}")
    private int batchSize;

    /**
     * 每 10 秒只负责“找候选”，真正的任务处理放在每条任务自己的事务里。
     * 这里不能加 @Transactional：否则一批任务共用一个事务，一条失败会把整批全部回滚。
     */
    @Override
    public void checkExpiring(String workerOwner) {
        List<CheckExpiringPojo> dueTasks = checkExpiringMapper.selectDueReminderTasks(batchSize);
        if (dueTasks.isEmpty()) {
            return;
        }

        log.info("本轮查到{}条到期待处理提醒任务，workerOwner={}", dueTasks.size(), workerOwner);

        /** 事务模板
          *transactionTemplate 事务模板
          */
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        for (CheckExpiringPojo task : dueTasks) {
            try {
                transactionTemplate.executeWithoutResult(status -> processTask(task, workerOwner));
            } catch (Exception e) {
                log.error("到期提醒任务处理失败，该任务事务已回滚：taskId={}，certificateId={}",
                        task.getId(), task.getCertificateId(), e);
            }
        }
    }

    /**
     * 一个事务只处理一条任务：领取、校验、写通知、更新成功状态。
     * 任何一步抛异常，这次事务里的 status、attempts、lease_until、通知都会一起回滚。
     */
    private void processTask(CheckExpiringPojo task, String workerOwner) {
        LocalDateTime now = LocalDateTime.now();
        //这是领取任务
        int claimed = certificateReminderTaskMapper.claimTask(
                task.getId(), workerOwner, now.plusMinutes(LEASE_MINUTES), now);
        if (claimed != 1) {
            log.debug("提醒任务已被其他执行者领取，跳过：taskId={}", task.getId());
            return;
        }

        if (!checkExpiring(task)) {
            int skipped = certificateReminderTaskMapper.markTaskSkipped(
                    task.getId(), workerOwner, "证书状态或到期日已不满足提醒条件", now);
            if (skipped != 1) {
                throw new IllegalStateException("提醒任务标记 SKIPPED 失败，taskId=" + task.getId());
            }
            log.info("提醒任务校验未通过，已标记 SKIPPED：taskId={}", task.getId());
            return;
        }

        RenewalCertificatePojo certificate =
                checkExpiringMapper.selectCertificateForReminder(task.getCertificateId());
        if (certificate == null) {
            throw new IllegalStateException("校验通过后未找到证书，certificateId=" + task.getCertificateId());
        }

        Long recipientId = resolveReminderRecipient(certificate);
        if (recipientId == null) {
            int skipped = certificateReminderTaskMapper.markTaskSkipped(
                    task.getId(), workerOwner, "未找到提醒接收人", now);
            if (skipped != 1) {
                throw new IllegalStateException("提醒任务标记 SKIPPED 失败，taskId=" + task.getId());
            }
            log.warn("提醒任务找不到收件人，已标记 SKIPPED：taskId={}，certificateId={}",
                    task.getId(), task.getCertificateId());
            return;
        }
        emailAsync.sendExpiryAsync(task);
        String stageText = stageText(task.getStage());
        String bizKey = "CERT_EXPIRE_" + task.getStage() + ":" + task.getCertificateId()
                + ":" + task.getExpireDate();
        String title = "证书到期提醒";
        String content = "您的证书《" + certificate.getName() + "》（证书编号：" + certificate.getCertNo()
                + "）将于 " + task.getExpireDate() + " 到期（" + stageText + "），请及时办理续期。";
        notificationMapper.insertNotificationWithBizKey(
                recipientId, title, content, "SYSTEM", bizKey, 0, now);
        Long notificationId = notificationMapper.selectIdByBizKey(bizKey);
        if (notificationId == null) {
            resetTask(task, workerOwner);
            throw new IllegalStateException("提醒通知写入后未找到通知记录，bizKey=" + bizKey);
        }

        int success = certificateReminderTaskMapper.markTaskSuccess(
                task.getId(), workerOwner, notificationId, now);
        if (success != 1) {
            resetTask(task, workerOwner);
            throw new IllegalStateException("提醒任务标记 SUCCESS 失败，taskId=" + task.getId());
        }
        log.info("到期提醒任务处理成功：taskId={}，notificationId={}", task.getId(), notificationId);
    }

    /**
     * 领取任务后再次读证书，校验的是任务对应的证书，而不是把任务 id 当证书 id。
     * 证书可被……删除提醒、到期日已变化、已经过期，都不应该继续发提醒。
     */
    public boolean checkExpiring(CheckExpiringPojo task) {
        if (task == null || task.getCertificateId() == null || task.getExpireDate() == null) {
            return false;
        }
        RenewalCertificatePojo certificate =
                checkExpiringMapper.selectCertificateForReminder(task.getCertificateId());
        if (certificate == null) {
            log.info("提醒任务校验失败：证书不存在或已删除，certificateId={}", task.getCertificateId());
            return false;
        }
        String status = certificate.getStatus();
        if (status == null
                || !REMINDABLE_STATUSES.contains(status.toUpperCase(Locale.ROOT))) {
            log.info("提醒任务校验失败：证书状态不可提醒，certificateId={}，status={}",
                    task.getCertificateId(), status);
            return false;
        }
        if (!Objects.equals(certificate.getExpireDate(), task.getExpireDate())) {
            log.info("提醒任务校验失败：证书到期日已变化，certificateId={}，taskExpireDate={}，currentExpireDate={}",
                    task.getCertificateId(), task.getExpireDate(), certificate.getExpireDate());
            return false;
        }
        if (task.getExpireDate().isBefore(LocalDate.now())) {
            log.info("提醒任务校验失败：证书已过期，certificateId={}，expireDate={}",
                    task.getCertificateId(), task.getExpireDate());
            return false;
        }
        return true;
    }

    /**失败后将任务重置，等待下一次检查*/
    public void resetTask(CheckExpiringPojo task, String workerOwner) {
        int attempts = task.getAttempts();
        int maxAttempts = task.getMaxAttempts();
        if(attempts < maxAttempts){
            int reset = certificateReminderTaskMapper.resetTask(
                    task.getId(), workerOwner, LocalDateTime.now(), attempts + 1);
            if (reset != 1) {
                throw new IllegalStateException("提醒任务重置失败，taskId=" + task.getId());
            }
            log.info("到期提醒任务已重置：taskId={}，attempts={}", task.getId(), attempts);
        }else{
            int skipped = certificateReminderTaskMapper.markTaskSkipped(
                    task.getId(), workerOwner, "已达到最大重试次数", LocalDateTime.now());
            if (skipped != 1) {
                throw new IllegalStateException("提醒任务标记 SKIPPED 失败，taskId=" + task.getId());
            }
            log.info("到期提醒任务已标记 SKIPPED：taskId={}，attempts={}", task.getId(), attempts);
        }


    }
    /**作用是确定提醒通知的接收人*/
    private Long resolveReminderRecipient(RenewalCertificatePojo certificate) {
        // 签发时写给谁，到期提醒就给谁：续期（尤其 DEPT、COMPANY）的申请人已在签发通知中确定。
        Long issuedRecipientId = notificationMapper.selectUserIdByBizKey(
                "CERT_ISSUED:" + certificate.getId());
        if (issuedRecipientId != null) {
            return issuedRecipientId;
        }
        if (certificate.getHolderId() == null || certificate.getHolderType() == null) {
            return null;
        }
        return switch (certificate.getHolderType().toUpperCase(Locale.ROOT)) {
            case "PERSON" -> certificate.getHolderId();
            case "DEPT" -> notificationMapper.selectActiveDeptManagerId(certificate.getHolderId());
            default -> null;
        };
    }

    /**根据阶段返回对应的文本描述*/
    private String stageText(String stage) {
        if ("30D".equals(stage)) {
            return "距到期30天";
        }
        if ("7D".equals(stage)) {
            return "距到期7天";
        }
        throw new IllegalArgumentException("未知的提醒阶段：" + stage);
    }
}
