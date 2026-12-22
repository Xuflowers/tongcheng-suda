-- ============================================================
-- 同城速送平台数据库建表脚本
-- 数据库：MySQL 8.0+，字符集 utf8mb4
-- 执行方式：mysql -u root -p < schema.sql
-- 设计依据：docs/adr/0002（订单为唯一聚合）、0004（账号单表）、0006（计价快照）
-- ============================================================

CREATE DATABASE IF NOT EXISTS tongcheng_suda
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE tongcheng_suda;

-- ------------------------------------------------------------
-- 1. 账号表：所有角色共用，"寄件人"不是一种账号类型
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `phone`       VARCHAR(11)  NOT NULL COMMENT '手机号，登录账号',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密存储）',
    `nickname`    VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '昵称',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER 普通用户 / RIDER 骑手 / ADMIN 管理员',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：1 正常，0 禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE = InnoDB COMMENT = '账号表';

-- ------------------------------------------------------------
-- 2. 骑手资质表：与账号表 1:1，仅骑手有记录
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `rider_profile`;
CREATE TABLE `rider_profile` (
    `id`              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`         BIGINT      NOT NULL COMMENT '账号 ID',
    `real_name`       VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `id_card`         VARCHAR(18) NOT NULL COMMENT '身份证号',
    `health_cert_no`  VARCHAR(50) NOT NULL DEFAULT '' COMMENT '健康证号',
    `audit_status`    VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '审核状态：PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回',
    `audit_remark`    VARCHAR(200) NOT NULL DEFAULT '' COMMENT '审核备注（驳回原因）',
    `accept_enabled`  TINYINT     NOT NULL DEFAULT 0 COMMENT '接单开关：1 开启，0 关闭',
    `accept_count`    INT         NOT NULL DEFAULT 0 COMMENT '累计接单数',
    `violation_count` INT         NOT NULL DEFAULT 0 COMMENT '违约次数（放弃接单累计）',
    `create_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    CONSTRAINT `fk_rider_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB COMMENT = '骑手资质表';

-- ------------------------------------------------------------
-- 3. 地址簿：寄件人常用地址，下单时选择以自动带出经纬度
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT        NOT NULL COMMENT '所属账号 ID',
    `contact_name`   VARCHAR(50)   NOT NULL COMMENT '联系人姓名',
    `contact_phone`  VARCHAR(11)   NOT NULL COMMENT '联系电话',
    `detail_address` VARCHAR(200)  NOT NULL COMMENT '详细地址',
    `longitude`      DECIMAL(10,6) NOT NULL COMMENT '经度',
    `latitude`       DECIMAL(10,6) NOT NULL COMMENT '纬度',
    `is_default`     TINYINT       NOT NULL DEFAULT 0 COMMENT '是否默认地址：1 是，0 否',
    `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB COMMENT = '地址簿';

-- ------------------------------------------------------------
-- 4. 订单表：唯一业务聚合
--    订单状态与支付状态正交：支付完成才进入骑手抢单池
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `delivery_order`;
CREATE TABLE `delivery_order` (
    `id`                    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`              VARCHAR(32)   NOT NULL COMMENT '订单号',
    `sender_id`             BIGINT        NOT NULL COMMENT '寄件人账号 ID',
    `rider_id`              BIGINT        DEFAULT NULL COMMENT '骑手账号 ID，未接单为 NULL',
    -- 取件地址快照
    `pickup_contact_name`   VARCHAR(50)   NOT NULL COMMENT '取件联系人',
    `pickup_contact_phone`  VARCHAR(11)   NOT NULL COMMENT '取件联系电话',
    `pickup_address`        VARCHAR(200)  NOT NULL COMMENT '取件详细地址',
    `pickup_longitude`      DECIMAL(10,6) NOT NULL COMMENT '取件经度',
    `pickup_latitude`       DECIMAL(10,6) NOT NULL COMMENT '取件纬度',
    -- 送达地址快照
    `delivery_contact_name`  VARCHAR(50)   NOT NULL COMMENT '收件联系人',
    `delivery_contact_phone` VARCHAR(11)   NOT NULL COMMENT '收件联系电话',
    `delivery_address`       VARCHAR(200)  NOT NULL COMMENT '送达详细地址',
    `delivery_longitude`     DECIMAL(10,6) NOT NULL COMMENT '送达经度',
    `delivery_latitude`      DECIMAL(10,6) NOT NULL COMMENT '送达纬度',
    -- 物品信息快照
    `item_type`             VARCHAR(50)   NOT NULL COMMENT '物品类型：文件/生鲜/数码/其他',
    `item_weight`           DECIMAL(6,2)  NOT NULL COMMENT '物品重量（公斤）',
    `item_remark`           VARCHAR(500)  NOT NULL DEFAULT '' COMMENT '物品备注',
    `item_photo`            VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '物品照片 URL',
    -- 距离与计价快照（下单时定格，见 ADR 0006）
    `distance`              DECIMAL(8,2)  NOT NULL COMMENT '估算里程（公里）',
    `base_fee`              DECIMAL(10,2) NOT NULL COMMENT '起步价',
    `distance_fee`          DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '里程费',
    `weight_fee`            DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '超重费',
    `night_fee`             DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '夜间加价',
    `total_fee`             DECIMAL(10,2) NOT NULL COMMENT '配送费总额',
    -- 支付
    `pay_status`            VARCHAR(20)   NOT NULL DEFAULT 'UNPAID' COMMENT '支付状态：UNPAID 未支付 / PAID 已支付',
    `pay_time`              DATETIME      DEFAULT NULL COMMENT '支付时间',
    `refund_amount`         DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '应退金额（只记录不真实退款）',
    -- 状态机：待接单 / 已接单 / 配送中 / 已签收 / 已取消 / 已关闭
    `status`                VARCHAR(20)   NOT NULL DEFAULT 'WAITING_ACCEPT' COMMENT 'WAITING_ACCEPT 待接单 / ACCEPTED 已接单 / DELIVERING 配送中 / SIGNED 已签收 / CANCELLED 已取消 / CLOSED 已关闭',
    `sign_code`             VARCHAR(4)    NOT NULL COMMENT '签收码（4 位数字）',
    `cancel_reason`         VARCHAR(200)  NOT NULL DEFAULT '' COMMENT '取消原因',
    `accept_time`           DATETIME      DEFAULT NULL COMMENT '接单时间',
    `pickup_time`           DATETIME      DEFAULT NULL COMMENT '取件时间',
    `sign_time`             DATETIME      DEFAULT NULL COMMENT '签收时间',
    `finish_time`           DATETIME      DEFAULT NULL COMMENT '取消或关闭时间',
    `create_time`           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    `update_time`           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_rider_id` (`rider_id`),
    -- 抢单条件更新与抢单大厅列表共用的索引
    KEY `idx_status_pay` (`status`, `pay_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB COMMENT = '配送订单表';

-- ------------------------------------------------------------
-- 5. 计价规则表：单行配置，管理员可改，仅影响新订单
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `pricing_rule`;
CREATE TABLE `pricing_rule` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `base_fee`      DECIMAL(10,2) NOT NULL DEFAULT 6.00 COMMENT '起步价（元）',
    `base_distance` DECIMAL(5,2)  NOT NULL DEFAULT 3.00 COMMENT '起步价包含里程（公里）',
    `per_km_fee`    DECIMAL(10,2) NOT NULL DEFAULT 2.00 COMMENT '超出里程每公里单价（元）',
    `free_weight`   DECIMAL(5,2)  NOT NULL DEFAULT 5.00 COMMENT '免费重量（公斤）',
    `per_kg_fee`    DECIMAL(10,2) NOT NULL DEFAULT 1.00 COMMENT '超重每公斤单价（元）',
    `night_start`   VARCHAR(5)    NOT NULL DEFAULT '22:00' COMMENT '夜间时段开始',
    `night_end`     VARCHAR(5)    NOT NULL DEFAULT '06:00' COMMENT '夜间时段结束',
    `night_fee`     DECIMAL(10,2) NOT NULL DEFAULT 3.00 COMMENT '夜间加价（元）',
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '计价规则表';

INSERT INTO `pricing_rule` (`id`) VALUES (1);

-- ------------------------------------------------------------
-- 6. 支付流水表：模拟支付记录，支撑支付幂等
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `pay_no`      VARCHAR(32)   NOT NULL COMMENT '支付流水号',
    `order_id`    BIGINT        NOT NULL COMMENT '订单 ID',
    `order_no`    VARCHAR(32)   NOT NULL COMMENT '订单号（冗余便于对账）',
    `amount`      DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `pay_type`    VARCHAR(20)   NOT NULL DEFAULT 'MOCK' COMMENT '支付方式：MOCK 模拟支付',
    `pay_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '支付时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_no` (`pay_no`),
    -- 一个订单只允许一条支付流水，从数据库层面保证支付幂等
    UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE = InnoDB COMMENT = '支付流水表';
