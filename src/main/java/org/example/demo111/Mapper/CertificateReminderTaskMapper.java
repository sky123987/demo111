package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Mapper
public interface CertificateReminderTaskMapper {
    /**
     * 为证书签发写入一条待执行的到期提醒。
     * 唯一键 (certificate_id, expire_date, stage) 保证同一张证书、同一到期日、同一阶段只生成一次。
     */
    @Insert("INSERT IGNORE INTO certificate_reminder_task " +
            "(certificate_id, expire_date, stage, available_at, status) " +
            "VALUES (#{certificateId}, #{expireDate}, #{stage}, #{availableAt}, 'PENDING')")
    int insertPendingTask(@Param("certificateId") Long certificateId,
                          @Param("expireDate") LocalDate expireDate,
                          @Param("stage") String stage,
                          @Param("availableAt") LocalDateTime availableAt);

    /**
     * 只允许一个执行者把 PENDING 任务领取成 RUNNING；条件更新本身就是乐观锁。
     */
    @Update("UPDATE certificate_reminder_task " +
            "SET status = 'RUNNING', worker_id = #{workerOwner}, lease_until = #{leaseUntil}, " +
            "attempts = attempts + 1, updated_at = #{now} " +
            "WHERE id = #{id} AND status = 'PENDING' AND available_at <= #{now}")
    int claimTask(@Param("id") Long id,
                  @Param("workerOwner") String workerOwner,
                  @Param("leaseUntil") LocalDateTime leaseUntil,
                  @Param("now") LocalDateTime now);

    @Update("UPDATE certificate_reminder_task " +
            "SET status = 'SUCCESS', notification_id = #{notificationId}, lease_until = NULL, " +
            "last_error = NULL, finished_at = #{now}, updated_at = #{now} " +
            "WHERE id = #{id} AND status = 'RUNNING' AND worker_id = #{workerOwner}")
    int markTaskSuccess(@Param("id") Long id,
                        @Param("workerOwner") String workerOwner,
                        @Param("notificationId") Long notificationId,
                        @Param("now") LocalDateTime now);

    @Update("UPDATE certificate_reminder_task " +
            "SET status = 'SKIPPED', lease_until = NULL, last_error = #{reason}, " +
            "finished_at = #{now}, updated_at = #{now} " +
            "WHERE id = #{id} AND status = 'RUNNING' AND worker_id = #{workerOwner}")
    int markTaskSkipped(@Param("id") Long id,
                        @Param("workerOwner") String workerOwner,
                        @Param("reason") String reason,
                        @Param("now") LocalDateTime now);
    @Update("UPDATE certificate_reminder_task  " +
            "SET status = 'PENDING', worker_id = NULL, lease_until = NULL,attempts = #{attempts} " +
            "last_error = #{reason}, finished_at = #{now}, updated_at = #{now} " +
            "WHERE id = #{id} AND status = 'RUNNING' AND worker_id = #{workerOwner}")
    int resetTask(@Param("id") Long id, @Param("workerOwner") String workerOwner, @Param("now") LocalDateTime now, @Param("attempts") Integer attempts);
}
