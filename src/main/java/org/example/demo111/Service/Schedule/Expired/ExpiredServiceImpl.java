package org.example.demo111.Service.Schedule.Expired;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Mapper.ExpiredMapper;
import org.example.demo111.Mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpiredServiceImpl implements ExpiredService {
    private final ExpiredMapper expiredMapper;
    private final NotificationMapper notificationMapper;
    private final PlatformTransactionManager transactionManager;

    @Value("${app.certificate.expire-batch-size:500}")
    private int expireBatchSize;

    @Override
    public void expired() {
        LocalDate today = LocalDate.now();
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        while (true) {
            Boolean hasMore;
            try {
                // 每次 execute 都会开启并提交一个独立事务，失败只回滚当前批次。
                hasMore = transactionTemplate.execute(status -> expireOneBatch(today));
            } catch (Exception e) {
                log.error("处理过期证书批次失败，当前批次事务已回滚", e);
                return;
            }

            if (!Boolean.TRUE.equals(hasMore)) {
                return;
            }
        }
    }

    /**
     * 一个事务处理一批：查询并锁定证书、置为 EXPIRED、删除这批证书的通知。
     */
    private boolean expireOneBatch(LocalDate today) {
        List<Long> expiredIds = expiredMapper.selectExpiredForUpdate(today, expireBatchSize);
        if (expiredIds.isEmpty()) {
            return false;
        }

        int updated = expiredMapper.updateExpired(expiredIds);
        if (updated != expiredIds.size()) {
            throw new IllegalStateException("过期证书更新条数不一致：预期 " + expiredIds.size()
                    + "，实际 " + updated);
        }

        int deletedNotifications = 0;
        for (Long certificateId : expiredIds) {
            deletedNotifications += notificationMapper.deleteByCertificateId(certificateId);
        }

        log.info("本批过期证书处理完成：证书 {} 张，删除关联通知 {} 条", updated, deletedNotifications);
        return expiredIds.size() == expireBatchSize;
    }
}
