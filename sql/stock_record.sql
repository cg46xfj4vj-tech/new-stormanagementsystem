-- ============================================================
-- 进销存记录表
-- 对应 com.storemanagement.End.Bean.StockRecord.StockRecord
-- 以及子类 StockRecord_In / StockRecord_Out
-- 字符集统一 utf8mb4，避免中文枚举描述存储问题
-- ============================================================

CREATE DATABASE IF NOT EXISTS store_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE store_management;

CREATE TABLE IF NOT EXISTS stock_record (
    record_id       VARCHAR(32)   NOT NULL COMMENT '记录ID，如 R2026001',
    supplier_id     VARCHAR(32)   NOT NULL COMMENT '供应商ID',
    product_id      VARCHAR(32)   NOT NULL COMMENT '商品ID',
    record_date     DATE          NOT NULL COMMENT '进货或销售日期',
    record_capacity VARCHAR(8)    NOT NULL COMMENT '类型：进货 / 销售',
    single_price    DECIMAL(12, 2) NOT NULL COMMENT '单价，必须大于 0',
    amount          DECIMAL(12, 2) NOT NULL COMMENT '数量，必须大于 0',
    state           VARCHAR(8)    NOT NULL DEFAULT '未完成' COMMENT '状态：未完成 / 已完成',
    PRIMARY KEY (record_id),
    KEY idx_supplier_id (supplier_id),
    KEY idx_product_id (product_id),
    KEY idx_record_date (record_date),
    CONSTRAINT chk_capacity CHECK (record_capacity IN ('进货', '销售')),
    CONSTRAINT chk_state CHECK (state IN ('未完成', '已完成')),
    CONSTRAINT chk_single_price CHECK (single_price > 0),
    CONSTRAINT chk_amount CHECK (amount > 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '进销存记录';

-- supplier / product 表建好后，再补外键（当前两张表还不存在，先不加）：
-- ALTER TABLE stock_record
--     ADD CONSTRAINT fk_record_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id),
--     ADD CONSTRAINT fk_record_product FOREIGN KEY (product_id) REFERENCES product (product_id);
