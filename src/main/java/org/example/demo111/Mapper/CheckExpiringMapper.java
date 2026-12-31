package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.demo111.Pojo.Certificate.RenewalCertificatePojo;
import org.example.demo111.Pojo.Schedule.CheckExpiringPojo;

import java.util.List;

@Mapper
public interface CheckExpiringMapper {
    /**
     * 查询已经到执行时间、还未被领取的到期提醒任务候选。
     * 逐条领取、校验和落库由 Service 的事务负责；按 available_at、id 排序保证顺序。
     */
    @Select("SELECT id, certificate_id, expire_date, stage, available_at " +
            "FROM certificate_reminder_task " +
            "WHERE status = 'PENDING' AND available_at <= NOW() " +
            "ORDER BY available_at ASC, id ASC " +
            "LIMIT #{batchSize}")
    List<CheckExpiringPojo> selectDueReminderTasks(@Param("batchSize") int batchSize);

    /**
     * 领取任务后读取证书，用于确认证书仍存在、状态可提醒、到期日未变化。
     */
    @Select("SELECT id, name, cert_no, holder_type, holder_id, expire_date, status " +
            "FROM certificate " +
            "WHERE id = #{certificateId} AND deleted = 0")
    RenewalCertificatePojo selectCertificateForReminder(@Param("certificateId") Long certificateId);
}
