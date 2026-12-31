-- =============================================================================
-- 2026-12-26  证书签发时预生成到期提醒任务
-- 目标数据库：cert_system（MySQL 9.7）
--
-- 说明：
--   1. 这张表对应“证书签发时预生成提醒任务”的方案：一张证书 × 一次到期日，
--      提前 30 天、7 天各生成一条记录。available_at 就是提醒可以被领取的时间。
--   2. 20261226_notification_schedule.sql 中的 job_task 是“每日扫表 + 分片”的
--      旧方案，已经不再使用；旧表不会被本脚本删除，留着不影响新方案。
--   3. 首次签发、续期生成新证书时，由 approve 逻辑写入本表；本脚本不写业务数据。
-- =============================================================================

CREATE TABLE IF NOT EXISTS certificate_reminder_task (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务主键',
    certificate_id  BIGINT       NOT NULL COMMENT '证书 id（签发产生的那张证书）',
    expire_date     DATE         NOT NULL COMMENT '生成任务时的证书到期日快照',
    stage           VARCHAR(8)   NOT NULL COMMENT '提前阶段：30D 或 7D',
    available_at    DATETIME     NOT NULL COMMENT '最早可执行时间：到期日前 30/7 天的 09:00:00',
    status          VARCHAR(16)  NOT NULL DEFAULT 'PENDING'
                                 COMMENT 'PENDING / RUNNING / SUCCESS / SKIPPED / DEAD',
    attempts        INT          NOT NULL DEFAULT 0 COMMENT '已领取次数',
    max_attempts    INT          NOT NULL DEFAULT 3 COMMENT '最大尝试次数',
    lease_until     DATETIME     NULL COMMENT '仅 RUNNING 使用：本次租约到期时间',
    worker_id       VARCHAR(100) NULL COMMENT '当前持有租约的 worker 标识',
    notification_id BIGINT       NULL COMMENT '提醒成功时写入的 notification.id',
    last_error      VARCHAR(1000) NULL COMMENT '最近一次失败原因摘要',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    finished_at     DATETIME     NULL COMMENT '最终完成、跳过或放弃的时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_reminder_cert_expire_stage (certificate_id, expire_date, stage),
    KEY idx_reminder_claim (status, available_at, id),
    KEY idx_reminder_lease (status, lease_until)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '证书到期提醒任务：签发时预生成，PENDING 用 available_at 决定何时可被领取';

-- 执行后检查：
--   SHOW CREATE TABLE certificate_reminder_task;
--   SELECT stage, available_at, status FROM certificate_reminder_task ORDER BY certificate_id, expire_date, stage;
