-- 2026-12-27  每日过期证书分批扫描索引
-- 目标数据库：cert_system
--
-- 查询条件：deleted = 0、status IN ('VALID', 'EXPIRING')、expire_date < 今天
-- 排序：expire_date, id；每次 LIMIT 500（app.certificate.expire-batch-size）。

ALTER TABLE certificate
    ADD INDEX idx_cert_expire_scan (deleted, status, expire_date, id);
