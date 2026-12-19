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

 Date: 19/12/2026 21:10:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for supplier
-- ----------------------------

CREATE DATABASE IF NOT EXISTS huangjunxuan
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE huangjunxuan;

DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier`  (
  `supplier_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '供应商ID',
  `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
  `supplier_capacity` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类型：生产商 / 批发商 / 零售商',
  `quantity` int NOT NULL DEFAULT 0 COMMENT '供货品类数',
  `max_amount` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT '最大供货额度',
  PRIMARY KEY (`supplier_id`) USING BTREE,
  CONSTRAINT `chk_supplier_capacity` CHECK (`supplier_capacity` in (_utf8mb4'生产商',_utf8mb4'批发商',_utf8mb4'零售商')),
  CONSTRAINT `chk_supplier_max_amount` CHECK (`max_amount` >= 0),
  CONSTRAINT `chk_supplier_quantity` CHECK (`quantity` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '供应商' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of supplier
-- ----------------------------
INSERT INTO `supplier` VALUES ('S001', '华东食品厂', '生产商', 12, 50000.00);
INSERT INTO `supplier` VALUES ('S002', '城西批发中心', '批发商', 30, 200000.00);
INSERT INTO `supplier` VALUES ('S003', '邻里便利店', '零售商', 8, 20000.00);

SET FOREIGN_KEY_CHECKS = 1;
