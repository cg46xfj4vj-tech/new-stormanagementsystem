-- ============================================================
-- 供应商表
-- 对应 com.storemanagement.End.Bean.Supplier.Supplier
-- 及子类 Supplier_Produce / Supplier_Wholesale / Supplier_Dealer
-- ============================================================

USE store_management;

CREATE TABLE IF NOT EXISTS supplier (
    supplier_id       VARCHAR(32)   NOT NULL COMMENT '供应商ID',
    supplier_name     VARCHAR(100)  NOT NULL COMMENT '名称',
    supplier_capacity VARCHAR(8)    NOT NULL COMMENT '类型：生产商 / 批发商 / 零售商',
    quantity          INT           NOT NULL DEFAULT 0 COMMENT '供货品类数',
    max_amount        DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '最大供货额度',
    PRIMARY KEY (supplier_id),
    CONSTRAINT chk_supplier_capacity CHECK (supplier_capacity IN ('生产商', '批发商', '零售商')),
    CONSTRAINT chk_supplier_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_supplier_max_amount CHECK (max_amount >= 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '供应商';
