-- =============================================================================
-- 2026-12-26  证书签发通知 / 到期提醒：第 1 步（建表）
-- 目标数据库：cert_system（MySQL 9.7）
-- 本文件只包含 DDL，不包含 Java 代码，也不插入业务数据。只需执行一次。
--
-- 设计约定：
--   1. notification.biz_key 是业务幂等键。
--      - 首次签发或续期批准生成新证书：CERT_ISSUED:{certificateId}
--      - 到期前 30 天提醒：CERT_EXPIRE_30D:{certificateId}:{expireDate}
--      - 到期前 7 天提醒： CERT_EXPIRE_7D:{certificateId}:{expireDate}
--      同一个 biz_key 只允许存在一条通知；手工通知的 biz_key 为 NULL，不受限制。
--   2. job_task 是“分片任务状态表”。每一行是一个可领取的分片，不是一张证书。
--      PENDING 用 available_at 判断何时能被领取；
--      RUNNING 用 lease_until 表示本次占用什么时候到期，两者不混用。
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 第 1 步：给通知表增加幂等键
-- -----------------------------------------------------------------------------
ALTER TABLE notification
    ADD COLUMN biz_key VARCHAR(128) NULL
        COMMENT '业务幂等键；NULL 表示普通通知，不参与唯一约束' AFTER type,
    ADD UNIQUE KEY uk_notification_biz_key (biz_key);

-- -----------------------------------------------------------------------------
-- 第 2 步：创建分片任务状态表
-- -----------------------------------------------------------------------------
CREATE TABLE job_task (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务主键',
    job_name      VARCHAR(64)  NOT NULL COMMENT '任务类型，如 CERT_EXPIRE_REMIND',
    biz_key       VARCHAR(100) NOT NULL COMMENT '同一轮任务的业务标识，如 2026-12-26:30D',
    shard_no      INT          NOT NULL DEFAULT 0 COMMENT '分片编号，从 0 开始',
    shard_total   INT          NOT NULL DEFAULT 1 COMMENT '分片总数',
    payload       JSON         NULL COMMENT '分片参数，如 stage/targetDate/shardStart/shardEnd/batchSize',
    cursor_id     BIGINT       NOT NULL DEFAULT 0 COMMENT '本分片已处理到的最大 certificate.id；初始 0',
    status        VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / RUNNING / SUCCESS / DEAD',
    attempts      INT          NOT NULL DEFAULT 0 COMMENT '已领取次数',
    max_attempts  INT          NOT NULL DEFAULT 3 COMMENT '最大领取次数',
    available_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                     COMMENT '仅 PENDING 使用：最早允许被领取的时间',
    lease_until   DATETIME     NULL COMMENT '仅 RUNNING 使用：本次租约到期时间；其他状态应为 NULL',
    worker_id     VARCHAR(100) NULL COMMENT '当前持有租约的 worker 标识',
    last_error    VARCHAR(1000) NULL COMMENT '最近一次失败原因摘要',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    finished_at   DATETIME     NULL COMMENT '最终完成（SUCCESS）或放弃（DEAD）的时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_job_shard (job_name, biz_key, shard_no),
    KEY idx_job_claim (status, available_at, id),
    KEY idx_job_lease (status, lease_until),
    KEY idx_job_created (job_name, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '后台任务分片状态表：PENDING 看 available_at，RUNNING 看 lease_until';

-- =============================================================================
-- 执行后的检查语句（在数据库控制台手动执行即可）：
--   SHOW CREATE TABLE notification;
--   SHOW CREATE TABLE job_task;
--   SHOW INDEX FROM job_task;
--
-- 预期：
--   notification 中存在 uk_notification_biz_key；
--   job_task 存在，且 uk_job_shard、idx_job_claim、idx_job_lease 存在。
--
-- 下一步（本文件不执行）：
--   为某一天生成 30D / 7D 两组分片 job_task，以及领取和分批扫描的 DML。
-- =============================================================================
