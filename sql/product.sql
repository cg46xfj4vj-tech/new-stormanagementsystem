-- ============================================================
-- 商品表
-- 对应 com.storemanagement.End.Bean.Product.Product
-- stock_line 不入库：Java 端按库存 / 5 计算
-- ============================================================

USE store_management;

CREATE TABLE IF NOT EXISTS product (
    product_id       VARCHAR(32)   NOT NULL COMMENT '商品ID',
    product_name     VARCHAR(100)  NOT NULL COMMENT '名称',
    supplier_id      VARCHAR(32)   NOT NULL COMMENT '供应商ID',
    purchase_price   DECIMAL(12, 2) NOT NULL COMMENT '进价',
    sale_price       DECIMAL(12, 2) NOT NULL COMMENT '售价',
    product_stock    DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '库存数量',
    product_capacity VARCHAR(8)    NOT NULL COMMENT '分类：食品 / 日用 / 烟酒 / 其他',
    product_state    VARCHAR(8)    NOT NULL DEFAULT '正常' COMMENT '状态：正常 / 偏低 / 缺货',
    PRIMARY KEY (product_id),
    KEY idx_product_supplier (supplier_id),
    CONSTRAINT chk_purchase_price CHECK (purchase_price >= 0),
    CONSTRAINT chk_sale_price CHECK (sale_price >= 0),
    CONSTRAINT chk_product_stock CHECK (product_stock >= 0),
    CONSTRAINT chk_product_capacity CHECK (product_capacity IN ('食品', '日用', '烟酒', '其他')),
    CONSTRAINT chk_product_state CHECK (product_state IN ('正常', '偏低', '缺货'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '商品';

-- 目前界面允许手填供应商ID，直接加外键会导致填错时插入失败，先只建索引；
-- 以后改为下拉选择供应商后再执行：
-- ALTER TABLE product
--     ADD CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id);
