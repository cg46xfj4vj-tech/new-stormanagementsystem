/*
 Navicat Premium Data Transfer

 Source Server         : shisan
 Source Server Type    : MySQL
 Source Server Version : 80046 (8.0.46)
 Source Host           : localhost:3306
 Source Schema         : store_management

 Target Server Type    : MySQL
 Target Server Version : 80046 (8.0.46)
 File Encoding         : 65001

 Date: 19/12/2026 21:10:51
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for stock_record
-- ----------------------------

CREATE DATABASE IF NOT EXISTS huangjunxuan
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE huangjunxuan;

DROP TABLE IF EXISTS `stock_record`;
CREATE TABLE `stock_record`  (
  `record_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '记录ID，如 R2026001',
  `supplier_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '供应商ID',
  `product_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品ID',
  `record_date` date NOT NULL COMMENT '进货或销售日期',
  `record_capacity` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类型：进货 / 销售',
  `single_price` decimal(12, 2) NOT NULL COMMENT '单价，必须大于 0',
  `amount` decimal(12, 2) NOT NULL COMMENT '数量，必须大于 0',
  `state` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '未完成' COMMENT '状态：未完成 / 已完成',
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `idx_supplier_id`(`supplier_id` ASC) USING BTREE,
  INDEX `idx_product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_record_date`(`record_date` ASC) USING BTREE,
  CONSTRAINT `chk_amount` CHECK (`amount` > 0),
  CONSTRAINT `chk_capacity` CHECK (`record_capacity` in (_utf8mb4'进货',_utf8mb4'销售')),
  CONSTRAINT `chk_single_price` CHECK (`single_price` > 0),
  CONSTRAINT `chk_state` CHECK (`state` in (_utf8mb4'未完成',_utf8mb4'已完成'))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '进销存记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of stock_record
-- ----------------------------
INSERT INTO `stock_record` VALUES ('R2026001', 'S001', 'P001', '2026-12-15', '进货', 1.20, 100.00, '已完成');
INSERT INTO `stock_record` VALUES ('R2026002', 'S001', 'P001', '2026-12-16', '销售', 2.00, 20.00, '已完成');
INSERT INTO `stock_record` VALUES ('R2026003', 'S002', 'P002', '2026-12-17', '进货', 8.00, 60.00, '已完成');
INSERT INTO `stock_record` VALUES ('R2026004', 'S001', 'P003', '2026-12-18', '销售', 5.00, 12.00, '已完成');
INSERT INTO `stock_record` VALUES ('R2026005', 'S003', 'P004', '2026-12-18', '进货', 45.00, 10.00, '未完成');
INSERT INTO `stock_record` VALUES ('R2026009', 'S001', 'P001', '2026-12-19', '进货', 10.00, 100.00, '已完成');

SET FOREIGN_KEY_CHECKS = 1;
