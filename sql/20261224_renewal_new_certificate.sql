-- 续期改为“新证换旧证”所需的结构变更。
-- 在 cert_system 库执行一次。

ALTER TABLE certificate_renewal
    ADD COLUMN new_certificate_id BIGINT NULL COMMENT '续期批准后生成的新证书ID（逻辑关联 certificate.id）' AFTER certificate_id,
    ADD COLUMN reject_reason VARCHAR(500) NULL COMMENT '续期驳回原因' AFTER remark;

CREATE INDEX idx_renewal_new_certificate_id ON certificate_renewal (new_certificate_id);

-- 新证沿用旧 cert_no，因此不能直接给 cert_no 加普通唯一索引（历史记录会重复）。
-- 用生成列只对“未删除且有效”的证书参与唯一约束：
-- 同一证书编号最多一张 VALID/EXPIRING 证书。
ALTER TABLE certificate
    ADD COLUMN active_cert_no VARCHAR(100)
        GENERATED ALWAYS AS (
            CASE WHEN deleted = 0 AND status IN ('VALID', 'EXPIRING') THEN cert_no ELSE NULL END
        ) STORED COMMENT '有效证书的唯一编号，用于保证同一编号只有一张有效证书',
    ADD UNIQUE INDEX uk_certificate_active_cert_no (active_cert_no);
