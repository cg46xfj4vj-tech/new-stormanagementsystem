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

 Date: 19/12/2026 21:09:21
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for product
-- ----------------------------

CREATE DATABASE IF NOT EXISTS huangjunxuan
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE huangjunxuan;

DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `product_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
  `supplier_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '供应商ID',
  `purchase_price` decimal(12, 2) NOT NULL COMMENT '进价',
  `sale_price` decimal(12, 2) NOT NULL COMMENT '售价',
  `product_stock` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT '库存数量',
  `product_capacity` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类：食品 / 日用 / 烟酒 / 其他',
  `product_state` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '正常' COMMENT '状态：正常 / 偏低 / 缺货',
  PRIMARY KEY (`product_id`) USING BTREE,
  INDEX `idx_product_supplier`(`supplier_id` ASC) USING BTREE,
  CONSTRAINT `chk_product_capacity` CHECK (`product_capacity` in (_utf8mb4'食品',_utf8mb4'日用',_utf8mb4'烟酒',_utf8mb4'其他')),
  CONSTRAINT `chk_product_state` CHECK (`product_state` in (_utf8mb4'正常',_utf8mb4'偏低',_utf8mb4'缺货')),
  CONSTRAINT `chk_product_stock` CHECK (`product_stock` >= 0),
  CONSTRAINT `chk_purchase_price` CHECK (`purchase_price` >= 0),
  CONSTRAINT `chk_sale_price` CHECK (`sale_price` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product
-- ----------------------------
INSERT INTO `product` VALUES ('P001', '矿泉水', 'S001', 1.20, 2.00, 300.00, '食品', '正常');
INSERT INTO `product` VALUES ('P002', '抽纸', 'S002', 8.00, 12.50, 60.00, '日用', '正常');
INSERT INTO `product` VALUES ('P003', '纯牛奶', 'S001', 3.50, 5.00, 15.00, '食品', '偏低');
INSERT INTO `product` VALUES ('P004', '白酒', 'S003', 45.00, 68.00, 0.00, '烟酒', '缺货');
INSERT INTO `product` VALUES ('P005', '面包', 'S001', 2.00, 3.00, 60.00, '食品', '正常');

SET FOREIGN_KEY_CHECKS = 1;
