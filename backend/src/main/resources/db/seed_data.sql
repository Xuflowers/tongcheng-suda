-- ============================================================
-- 同城速送平台 演示数据
-- 执行方式：
--   mysql -u root -p --default-character-set=utf8mb4 tongcheng_suda < seed_data.sql
-- 特性：幂等，可重复执行（已存在的记录会跳过，不会清空手工测试数据）
-- 所有账号初始密码均为 123456
-- ============================================================
SET NAMES utf8mb4;

USE tongcheng_suda;

-- ------------------------------------------------------------
-- 1. 修正历史脚本按 GBK 编码写入造成的物品类型乱码
-- ------------------------------------------------------------
UPDATE delivery_order SET item_type = '文件票据' WHERE item_type IN ('鏂囦欢绁ㄦ嵁', '鏂囦欢绁╂嵁');
UPDATE delivery_order SET item_type = '食品生鲜' WHERE item_type IN ('椋熷搧鐢熼矞', '椋熷搧鐢熼矟');

-- ------------------------------------------------------------
-- 2. 演示账号（昵称统一为中文，便于演示）
-- ------------------------------------------------------------
UPDATE user SET nickname = '王小明' WHERE phone = '13900000001';
UPDATE user SET nickname = '张伟'   WHERE phone = '13900000002';
UPDATE user SET nickname = '李四'   WHERE phone = '13900000003';
UPDATE user SET nickname = '平台管理员' WHERE phone = '13900000000';

-- 新增寄件人与骑手（密码哈希与已有演示账号一致，明文均为 123456）
INSERT IGNORE INTO user (phone, password, nickname, role, status) VALUES
('13900000004', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '鲜果铺（商户）', 'USER', 1),
('13900000005', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '陈静', 'USER', 1),
('13900000006', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '李强', 'RIDER', 1),
('13900000007', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '王芳', 'RIDER', 1);

-- 骑手资质：张伟、李强已通过且开启接单；王芳待审核；李四已驳回
UPDATE rider_profile rp JOIN user u ON u.id = rp.user_id
   SET rp.real_name = '张伟', rp.audit_status = 'APPROVED', rp.accept_enabled = 1
 WHERE u.phone = '13900000002';
UPDATE rider_profile rp JOIN user u ON u.id = rp.user_id
   SET rp.real_name = '李四', rp.audit_status = 'REJECTED', rp.accept_enabled = 0,
       rp.audit_remark = '健康证已过期，请重新提交'
 WHERE u.phone = '13900000003';

INSERT IGNORE INTO rider_profile (user_id, real_name, id_card, health_cert_no, audit_status, audit_remark, accept_enabled, accept_count, violation_count)
SELECT u.id, '李强', '350102199203031234', 'JK2024006', 'APPROVED', '资质齐全', 1, 0, 0
  FROM user u WHERE u.phone = '13900000006';

INSERT IGNORE INTO rider_profile (user_id, real_name, id_card, health_cert_no, audit_status, audit_remark, accept_enabled, accept_count, violation_count)
SELECT u.id, '王芳', '350102199505051234', 'JK2024007', 'PENDING', '', 0, 0, 0
  FROM user u WHERE u.phone = '13900000007';

-- 赵磊：审核通过且开启接单；刘洋：审核通过但未开接单开关（演示不进入抢单池）；
-- 周敏：待审核（与王芳一起构成管理端两条待审记录）
INSERT IGNORE INTO user (phone, password, nickname, role, status) VALUES
('13900000008', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '赵磊', 'RIDER', 1),
('13900000009', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '刘洋', 'RIDER', 1),
('13900000010', '$2a$10$3dk3EXI5WPnC58cCdTVLXOv7Rp0SXPL9V7s2q3tY4ZUzffuLgBsYi', '周敏', 'RIDER', 1);

INSERT IGNORE INTO rider_profile (user_id, real_name, id_card, health_cert_no, audit_status, audit_remark, accept_enabled, accept_count, violation_count)
SELECT u.id, '赵磊', '350102199011111234', 'JK2024008', 'APPROVED', '资质齐全', 1, 0, 1
  FROM user u WHERE u.phone = '13900000008';

INSERT IGNORE INTO rider_profile (user_id, real_name, id_card, health_cert_no, audit_status, audit_remark, accept_enabled, accept_count, violation_count)
SELECT u.id, '刘洋', '350102199202021234', 'JK2024009', 'APPROVED', '资质齐全', 0, 0, 0
  FROM user u WHERE u.phone = '13900000009';

INSERT IGNORE INTO rider_profile (user_id, real_name, id_card, health_cert_no, audit_status, audit_remark, accept_enabled, accept_count, violation_count)
SELECT u.id, '周敏', '350102199707071234', 'JK2024010', 'PENDING', '', 0, 0, 0
  FROM user u WHERE u.phone = '13900000010';

-- 张伟曾有 2 次放弃接单，用于演示骑手违约计数
UPDATE rider_profile rp JOIN user u ON u.id = rp.user_id
   SET rp.violation_count = 2
 WHERE u.phone = '13900000002';

-- ------------------------------------------------------------
-- 3. 地址簿（王小明，10 个福州常用地点）
-- ------------------------------------------------------------
SET @s1 = (SELECT id FROM user WHERE phone = '13900000001');

INSERT IGNORE INTO address_book (user_id, contact_name, contact_phone, detail_address, longitude, latitude, is_default)
SELECT @s1, t.n, t.p, t.a, t.lng, t.lat, t.d
FROM (
    SELECT '王小明' AS n, '13900000001' AS p, '福州市鼓楼区五四路 128 号 三盛国际中心' AS a, 119.302000 AS lng, 26.082000 AS lat, 1 AS d UNION ALL
    SELECT '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000, 0 UNION ALL
    SELECT '林小雨', '13800000011', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000, 0 UNION ALL
    SELECT '陈静',   '13900000005', '福州市仓山区金山大道 619 号 万象城', 119.268000, 26.041000, 0 UNION ALL
    SELECT '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000, 0 UNION ALL
    SELECT '林小雨', '13800000011', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000, 0 UNION ALL
    SELECT '陈静',   '13900000005', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000, 0 UNION ALL
    SELECT '王小明', '13900000001', '福州市仓山区上三路 8 号 福建师范大学', 119.301000, 26.032000, 0 UNION ALL
    SELECT '林小雨', '13800000011', '福州市晋安区福新中路 173 号 五四北泰禾', 119.326000, 26.104000, 0 UNION ALL
    SELECT '陈静',   '13900000005', '福州市马尾区江滨东大道 111 号 名城中心', 119.455000, 26.027000, 0
) t
WHERE NOT EXISTS (
    SELECT 1 FROM address_book ab WHERE ab.user_id = @s1 AND ab.detail_address = t.a
);

-- ------------------------------------------------------------
-- 4. 订单演示数据
--    覆盖待接单（已付/未付）、已接单、配送中、已签收、已取消、已关闭
--    order_no 以 DM 开头，便于与真实下单区分
-- ------------------------------------------------------------
SET @s3 = (SELECT id FROM user WHERE phone = '13900000004');
SET @r1 = (SELECT id FROM user WHERE phone = '13900000002');
SET @r2 = (SELECT id FROM user WHERE phone = '13900000006');
SET @r3 = (SELECT id FROM user WHERE phone = '13900000008');

INSERT IGNORE INTO delivery_order
(order_no, sender_id, rider_id, pickup_contact_name, pickup_contact_phone, pickup_address, pickup_longitude, pickup_latitude,
 delivery_contact_name, delivery_contact_phone, delivery_address, delivery_longitude, delivery_latitude,
 item_type, item_weight, item_remark, item_photo, distance, base_fee, distance_fee, weight_fee, night_fee, total_fee,
 pay_status, pay_time, refund_amount, status, sign_code, cancel_reason, accept_time, pickup_time, sign_time, finish_time, create_time)
VALUES
-- 待接单·未支付（可演示支付）
('DM2026000001', @s1, NULL, '王小明', '13900000001', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '林小雨', '13800000011', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '文件票据', 2.00, '合同原件，请勿折叠', '', 4.20, 6.00, 2.40, 0.00, 0.00, 8.40,
 'UNPAID', NULL, 0.00, 'WAITING_ACCEPT', '3186', '', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 10 MINUTE)),
-- 待接单·已支付（可演示抢单）
('DM2026000002', @s1, NULL, '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '陈静', '13900000005', '福州市仓山区金山大道 619 号 万象城', 119.268000, 26.041000,
 '数码产品', 3.00, '笔记本电脑，需轻放', '', 6.50, 6.00, 7.00, 0.00, 0.00, 13.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 24 MINUTE), 0.00, 'WAITING_ACCEPT', '7402', '', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 25 MINUTE)),
-- 已接单（待取件）
('DM2026000003', @s1, @r1, '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '林小雨', '13800000011', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '食品生鲜', 1.50, '生鲜需保温', '', 2.80, 6.00, 0.00, 0.00, 0.00, 6.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 41 MINUTE), 0.00, 'ACCEPTED', '5629', '',
 DATE_SUB(NOW(), INTERVAL 30 MINUTE), NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 42 MINUTE)),
-- 配送中（已取件）
('DM2026000004', @s1, @r1, '王小明', '13900000001', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '陈静', '13900000005', '福州市仓山区上三路 8 号 福建师范大学', 119.301000, 26.032000,
 '衣物鞋包', 6.00, '两件冬装', '', 7.20, 6.00, 8.40, 1.00, 0.00, 15.40,
 'PAID', DATE_SUB(NOW(), INTERVAL 121 MINUTE), 0.00, 'DELIVERING', '2047', '',
 DATE_SUB(NOW(), INTERVAL 115 MINUTE), DATE_SUB(NOW(), INTERVAL 90 MINUTE), NULL, NULL, DATE_SUB(NOW(), INTERVAL 122 MINUTE)),
-- 已签收（今天，张伟）
('DM2026000005', @s1, @r1, '王小明', '13900000001', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '林小雨', '13800000011', '福州市晋安区福新中路 173 号 五四北泰禾', 119.326000, 26.104000,
 '鲜花蛋糕', 2.00, '生日蛋糕，勿倒置', '', 3.40, 6.00, 0.80, 0.00, 0.00, 6.80,
 'PAID', DATE_SUB(NOW(), INTERVAL 181 MINUTE), 0.00, 'SIGNED', '8813', '',
 DATE_SUB(NOW(), INTERVAL 176 MINUTE), DATE_SUB(NOW(), INTERVAL 170 MINUTE), DATE_SUB(NOW(), INTERVAL 145 MINUTE), DATE_SUB(NOW(), INTERVAL 145 MINUTE), DATE_SUB(NOW(), INTERVAL 182 MINUTE)),
-- 已签收（今天，李强）
('DM2026000006', @s1, @r2, '王小明', '13900000001', '福州市仓山区金山大道 619 号 万象城', 119.268000, 26.041000,
 '陈静', '13900000005', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '文件票据', 8.00, '标书一箱', '', 9.50, 6.00, 13.00, 3.00, 0.00, 22.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 301 MINUTE), 0.00, 'SIGNED', '6674', '',
 DATE_SUB(NOW(), INTERVAL 295 MINUTE), DATE_SUB(NOW(), INTERVAL 288 MINUTE), DATE_SUB(NOW(), INTERVAL 265 MINUTE), DATE_SUB(NOW(), INTERVAL 265 MINUTE), DATE_SUB(NOW(), INTERVAL 302 MINUTE)),
-- 已签收（今天，商户单）
('DM2026000007', @s3, @r2, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '食品生鲜', 3.00, '水果礼盒，需冷链', '', 12.00, 6.00, 18.00, 0.00, 0.00, 24.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 361 MINUTE), 0.00, 'SIGNED', '4471', '',
 DATE_SUB(NOW(), INTERVAL 356 MINUTE), DATE_SUB(NOW(), INTERVAL 350 MINUTE), DATE_SUB(NOW(), INTERVAL 330 MINUTE), DATE_SUB(NOW(), INTERVAL 330 MINUTE), DATE_SUB(NOW(), INTERVAL 362 MINUTE)),
-- 已取消（寄件人取消，未支付）
('DM2026000008', @s1, NULL, '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '林小雨', '13800000011', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '其他', 1.00, '临时不需要了', '', 5.10, 6.00, 4.20, 0.00, 0.00, 10.20,
 'UNPAID', NULL, 0.00, 'CANCELLED', '1925', '临时不需要了', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1440 MINUTE), DATE_SUB(NOW(), INTERVAL 1500 MINUTE)),
-- 已关闭（超时无人接单）
('DM2026000009', @s1, NULL, '王小明', '13900000001', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '陈静', '13900000005', '福州市马尾区江滨东大道 111 号 名城中心', 119.455000, 26.027000,
 '其他', 1.00, '雨伞一把', '', 4.60, 6.00, 3.20, 0.00, 0.00, 9.20,
 'PAID', DATE_SUB(NOW(), INTERVAL 1560 MINUTE), 0.00, 'CLOSED', '3097', '',
 NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1530 MINUTE), DATE_SUB(NOW(), INTERVAL 1560 MINUTE)),
-- 昨日已签收（张伟）
('DM2026000010', @s1, @r1, '王小明', '13900000001', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '林小雨', '13800000011', '福州市晋安区福新中路 173 号 五四北泰禾', 119.326000, 26.104000,
 '数码产品', 2.00, '手机配件', '', 5.60, 6.00, 5.20, 0.00, 0.00, 11.20,
 'PAID', DATE_SUB(NOW(), INTERVAL 1 DAY), 0.00, 'SIGNED', '5530', '',
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 10 MINUTE),
-- 前日已签收（李强）
('DM2026000011', @s3, @r2, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '陈静', '13900000005', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '食品生鲜', 4.00, '两箱苹果', '', 5.60, 6.00, 5.20, 0.00, 0.00, 11.20,
 'PAID', DATE_SUB(NOW(), INTERVAL 2 DAY), 0.00, 'SIGNED', '2218', '',
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 15 MINUTE),
-- 已取消（已支付并记录应退金额）
('DM2026000012', @s1, NULL, '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '林小雨', '13800000011', '福州市仓山区上三路 8 号 福建师范大学', 119.301000, 26.032000,
 '其他', 2.00, '寄错地址', '', 6.00, 6.00, 6.00, 0.00, 0.00, 12.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 3 DAY), 12.00, 'CANCELLED', '7734', '寄错地址，重新下单',
 NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 20 MINUTE),
-- 夜间单（已签收，含夜间费）
('DM2026000013', @s1, @r2, '王小明', '13900000001', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '陈静', '13900000005', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '文件票据', 2.00, '夜间加急', '', 5.00, 6.00, 4.00, 0.00, 3.00, 13.00,
 'PAID', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:25:00'), 0.00, 'SIGNED', '9014', '',
 TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:30:00'),
 TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:40:00'),
 TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:58:00'),
 TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:58:00'),
 TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '23:20:00')),
-- 待接单·已支付（商户单，可演示抢单）
('DM2026000014', @s3, NULL, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '食品生鲜', 2.50, '当日现切果盒', '', 10.20, 6.00, 14.40, 0.00, 0.00, 20.40,
 'PAID', DATE_SUB(NOW(), INTERVAL 16 MINUTE), 0.00, 'WAITING_ACCEPT', '6253', '', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 17 MINUTE)),
-- ===== 以下为历史订单，与三位寄件人、三位骑手交叉关联，支撑近 10 天统计 =====
-- 昨天：张伟、赵磊各一单
('DM2026000015', @s1, @r1, '王小明', '13900000001', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '陈静', '13900000005', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '文件票据', 2.00, '发票文件', '', 3.20, 6.00, 0.40, 0.00, 0.00, 6.40,
 'PAID', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 45 MINUTE, 0.00, 'SIGNED', '1194', '',
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 40 MINUTE, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 35 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 10 MINUTE, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 10 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 46 MINUTE),
('DM2026000016', @s3, @r3, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '食品生鲜', 3.00, '三份果切拼盘', '', 6.00, 6.00, 6.00, 0.00, 0.00, 12.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR, 0.00, 'SIGNED', '2276', '',
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR + INTERVAL 5 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR + INTERVAL 12 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR + INTERVAL 40 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR + INTERVAL 40 MINUTE,
 DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR - INTERVAL 2 MINUTE),
-- 前天：李强、赵磊
('DM2026000017', @s1, @r2, '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '林小雨', '13800000011', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '衣物鞋包', 1.00, '一件外套', '', 4.50, 6.00, 3.00, 0.00, 0.00, 9.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 2 DAY), 0.00, 'SIGNED', '3381', '',
 DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 6 MINUTE, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 14 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 42 MINUTE, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 42 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 3 MINUTE),
('DM2026000018', @s5, @r3, '陈静', '13900000005', '福州市仓山区上三路 8 号 福建师范大学', 119.301000, 26.032000,
 '王小明', '13900000001', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '数码产品', 1.00, '充电宝', '', 2.50, 6.00, 0.00, 0.00, 0.00, 6.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR, 0.00, 'SIGNED', '4408', '',
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR + INTERVAL 4 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR + INTERVAL 10 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR + INTERVAL 33 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR + INTERVAL 33 MINUTE,
 DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR - INTERVAL 6 MINUTE),
-- 3~5 天前：三位骑手交替
('DM2026000019', @s1, @r3, '王小明', '13900000001', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '陈静', '13900000005', '福州市仓山区金山大道 619 号 万象城', 119.268000, 26.041000,
 '文件票据', 5.00, '一箱资料', '', 8.00, 6.00, 10.00, 0.00, 0.00, 16.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR, 0.00, 'SIGNED', '5521', '',
 DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR + INTERVAL 8 MINUTE,
 DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR + INTERVAL 20 MINUTE,
 DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR + INTERVAL 65 MINUTE,
 DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR + INTERVAL 65 MINUTE,
 DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR - INTERVAL 5 MINUTE),
('DM2026000020', @s3, @r3, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '林小雨', '13800000011', '福州市晋安区福新中路 173 号 五四北泰禾', 119.326000, 26.104000,
 '食品生鲜', 2.00, '两箱牛奶', '', 11.00, 6.00, 16.00, 0.00, 0.00, 22.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR, 0.00, 'SIGNED', '6632', '',
 DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR + INTERVAL 10 MINUTE,
 DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR + INTERVAL 25 MINUTE,
 DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR + INTERVAL 80 MINUTE,
 DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR + INTERVAL 80 MINUTE,
 DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 4 HOUR - INTERVAL 8 MINUTE),
('DM2026000021', @s1, @r1, '王小明', '13900000001', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '陈静', '13900000005', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '其他', 7.00, '两件行李', '', 5.00, 6.00, 4.00, 2.00, 0.00, 12.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR, 0.00, 'SIGNED', '7743', '',
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR + INTERVAL 7 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR + INTERVAL 15 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR + INTERVAL 55 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR + INTERVAL 55 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 1 HOUR - INTERVAL 9 MINUTE),
('DM2026000022', @s5, @r3, '陈静', '13900000005', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '鲜花蛋糕', 1.00, '生日花束', '', 3.90, 6.00, 1.80, 0.00, 0.00, 7.80,
 'PAID', DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR, 0.00, 'SIGNED', '8854', '',
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR + INTERVAL 5 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR + INTERVAL 12 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR + INTERVAL 38 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR + INTERVAL 38 MINUTE,
 DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 7 HOUR - INTERVAL 4 MINUTE),
-- 6~10 天前：统计曲线尾部
('DM2026000023', @s1, @r2, '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '林小雨', '13800000011', '福州市马尾区江滨东大道 111 号 名城中心', 119.455000, 26.027000,
 '数码产品', 2.00, '平板电脑', '', 6.80, 6.00, 7.60, 0.00, 0.00, 13.60,
 'PAID', DATE_SUB(NOW(), INTERVAL 6 DAY), 0.00, 'SIGNED', '9965', '',
 DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 6 MINUTE, DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 15 MINUTE,
 DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 58 MINUTE, DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 58 MINUTE,
 DATE_SUB(NOW(), INTERVAL 6 DAY) - INTERVAL 2 MINUTE),
('DM2026000024', @s3, @r1, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '陈静', '13900000005', '福州市仓山区上三路 8 号 福建师范大学', 119.301000, 26.032000,
 '食品生鲜', 3.00, '一箱苹果', '', 4.00, 6.00, 2.00, 0.00, 0.00, 8.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 7 DAY), 0.00, 'SIGNED', '1086', '',
 DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 5 MINUTE, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 12 MINUTE,
 DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 35 MINUTE, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 35 MINUTE,
 DATE_SUB(NOW(), INTERVAL 7 DAY) - INTERVAL 3 MINUTE),
('DM2026000025', @s1, @r3, '王小明', '13900000001', '福州市晋安区福新中路 173 号 五四北泰禾', 119.326000, 26.104000,
 '林小雨', '13800000011', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '文件票据', 2.00, '合同一式两份', '', 9.00, 6.00, 12.00, 0.00, 0.00, 18.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 8 DAY), 0.00, 'SIGNED', '2197', '',
 DATE_SUB(NOW(), INTERVAL 8 DAY) + INTERVAL 9 MINUTE, DATE_SUB(NOW(), INTERVAL 8 DAY) + INTERVAL 18 MINUTE,
 DATE_SUB(NOW(), INTERVAL 8 DAY) + INTERVAL 70 MINUTE, DATE_SUB(NOW(), INTERVAL 8 DAY) + INTERVAL 70 MINUTE,
 DATE_SUB(NOW(), INTERVAL 8 DAY) - INTERVAL 5 MINUTE),
('DM2026000026', @s5, @r2, '陈静', '13900000005', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '王小明', '13900000001', '福州市鼓楼区东街口 大洋百货 5 楼', 119.296000, 26.081000,
 '其他', 1.00, '钥匙一串', '', 2.00, 6.00, 0.00, 0.00, 0.00, 6.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 9 DAY), 0.00, 'SIGNED', '3208', '',
 DATE_SUB(NOW(), INTERVAL 9 DAY) + INTERVAL 4 MINUTE, DATE_SUB(NOW(), INTERVAL 9 DAY) + INTERVAL 9 MINUTE,
 DATE_SUB(NOW(), INTERVAL 9 DAY) + INTERVAL 26 MINUTE, DATE_SUB(NOW(), INTERVAL 9 DAY) + INTERVAL 26 MINUTE,
 DATE_SUB(NOW(), INTERVAL 9 DAY) - INTERVAL 1 MINUTE),
-- 超时关闭（无人接单，进入完成率分母）
('DM2026000027', @s1, NULL, '王小明', '13900000001', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '陈静', '13900000005', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '其他', 1.00, '雨具', '', 5.50, 6.00, 5.00, 0.00, 0.00, 11.00,
 'PAID', DATE_SUB(NOW(), INTERVAL 6 DAY) - INTERVAL 5 HOUR, 0.00, 'CLOSED', '4319', '',
 NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 6 DAY) - INTERVAL 5 HOUR + INTERVAL 30 MINUTE,
 DATE_SUB(NOW(), INTERVAL 6 DAY) - INTERVAL 5 HOUR - INTERVAL 1 MINUTE),
-- 寄件人取消（已支付，记录应退金额）
('DM2026000028', @s3, @r1, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '林小雨', '13800000011', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '食品生鲜', 3.00, '客户改约', '', 7.70, 6.00, 9.40, 0.00, 0.00, 15.40,
 'PAID', DATE_SUB(NOW(), INTERVAL 10 DAY), 15.40, 'CANCELLED', '5420', '客户临时改约，协商取消',
 DATE_SUB(NOW(), INTERVAL 10 DAY) + INTERVAL 3 MINUTE, NULL, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY) + INTERVAL 20 MINUTE,
 DATE_SUB(NOW(), INTERVAL 10 DAY) - INTERVAL 2 MINUTE),
-- ===== 今日已完成订单：固定当天时刻，保证管理端「当日统计」始终有数 =====
('DM2026000029', @s1, @r1, '王小明', '13900000001', '福州市鼓楼区五四路 128 号 三盛国际中心', 119.302000, 26.082000,
 '陈静', '13900000005', '福州市台江区江滨西大道 366 号 融侨中心', 119.314000, 26.058000,
 '文件票据', 1.00, '早间文件', '', 3.60, 6.00, 1.20, 0.00, 0.00, 7.20,
 'PAID', TIMESTAMP(CURDATE(), '08:20:00'), 0.00, 'SIGNED', '6371', '',
 TIMESTAMP(CURDATE(), '08:25:00'), TIMESTAMP(CURDATE(), '08:32:00'), TIMESTAMP(CURDATE(), '08:55:00'),
 TIMESTAMP(CURDATE(), '08:55:00'), TIMESTAMP(CURDATE(), '08:18:00')),
('DM2026000030', @s3, @r2, '鲜果铺（商户）', '13900000004', '福州市仓山区金山大道 619 号 万象城 1 层', 119.268000, 26.041000,
 '王小明', '13900000001', '福州市晋安区东二环泰禾广场 3 号楼', 119.334000, 26.086000,
 '食品生鲜', 4.00, '上午果盒配送', '', 10.50, 6.00, 15.00, 0.00, 0.00, 21.00,
 'PAID', TIMESTAMP(CURDATE(), '10:05:00'), 0.00, 'SIGNED', '7482', '',
 TIMESTAMP(CURDATE(), '10:10:00'), TIMESTAMP(CURDATE(), '10:18:00'), TIMESTAMP(CURDATE(), '10:52:00'),
 TIMESTAMP(CURDATE(), '10:52:00'), TIMESTAMP(CURDATE(), '10:02:00')),
('DM2026000031', @s5, @r1, '陈静', '13900000005', '福州市台江区五一中路 158 号 大利嘉城', 119.306000, 26.067000,
 '林小雨', '13800000011', '福州市鼓楼区软件大道 89 号 福州软件园 A 区', 119.281000, 26.096000,
 '数码产品', 2.00, '午后配件', '', 6.20, 6.00, 6.40, 0.00, 0.00, 12.40,
 'PAID', TIMESTAMP(CURDATE(), '14:30:00'), 0.00, 'SIGNED', '8593', '',
 TIMESTAMP(CURDATE(), '14:36:00'), TIMESTAMP(CURDATE(), '14:44:00'), TIMESTAMP(CURDATE(), '15:12:00'),
 TIMESTAMP(CURDATE(), '15:12:00'), TIMESTAMP(CURDATE(), '14:28:00'));

-- ------------------------------------------------------------
-- 5. 支付流水（为演示订单中的已支付订单补齐，便于演示支付记录）
--    走 INSERT IGNORE，order_id 上有唯一索引，重复执行不会重复插入
-- ------------------------------------------------------------
INSERT IGNORE INTO payment_record (pay_no, order_id, order_no, amount, pay_type, pay_time)
SELECT CONCAT('PAY', REPLACE(o.order_no, 'DM', '2026')), o.id, o.order_no, o.total_fee, 'MOCK',
       COALESCE(o.pay_time, o.create_time)
  FROM delivery_order o
 WHERE o.pay_status = 'PAID'
   AND NOT EXISTS (SELECT 1 FROM payment_record p WHERE p.order_id = o.id);

-- ------------------------------------------------------------
-- 6. 骑手累计接单数（与已签收订单数对齐）
-- ------------------------------------------------------------
UPDATE rider_profile rp
   SET rp.accept_count = (SELECT COUNT(*) FROM delivery_order o WHERE o.rider_id = rp.user_id AND o.status = 'SIGNED')
 WHERE rp.user_id IN (@r1, @r2, @r3);
