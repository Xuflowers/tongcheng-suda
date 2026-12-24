-- 管理端列表不带固定过滤条件，先清空其余测试种子遗留的 9xxx 区间数据，保证断言稳定
DELETE FROM delivery_order WHERE id BETWEEN 9000 AND 9999;
DELETE FROM rider_profile WHERE id BETWEEN 9000 AND 9599;
DELETE FROM `user` WHERE id BETWEEN 9000 AND 9599;

INSERT INTO `user` (id, phone, password, nickname, role, status) VALUES
    (9501, '13900009501', 'x', '寄件人', 'USER', 1),
    (9502, '13900009502', 'x', '骑手甲', 'RIDER', 1),
    (9503, '13900009503', 'x', '骑手乙', 'RIDER', 1);

INSERT INTO rider_profile (id, user_id, real_name, id_card, audit_status, accept_enabled) VALUES
    (9502, 9502, '骑手甲', '350100199001010055', 'APPROVED', 1),
    (9503, 9503, '骑手乙', '350100199001010066', 'APPROVED', 1);

INSERT INTO delivery_order (id, order_no, sender_id, rider_id,
    pickup_contact_name, pickup_contact_phone, pickup_address, pickup_longitude, pickup_latitude,
    delivery_contact_name, delivery_contact_phone, delivery_address, delivery_longitude, delivery_latitude,
    item_type, item_weight, item_remark, distance, base_fee, distance_fee, weight_fee, night_fee, total_fee,
    pay_status, pay_time, status, sign_code, cancel_reason, refund_amount,
    accept_time, pickup_time, sign_time, finish_time, create_time)
VALUES
    (9401, 'TC9401', 9501, NULL,
     '张寄', '13900009501', '福州市鼓楼区五四路 1 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 2 号', 119.310000, 26.090000,
     '文件', 1.00, '', 1.45, 6.00, 2.00, 0.00, 0.00, 8.00,
     'PAID', '2026-12-20 10:01:00', 'WAITING_ACCEPT', '1234', '', 0.00,
     NULL, NULL, NULL, NULL, '2026-12-20 10:00:00'),
    (9402, 'TC9402', 9501, 9502,
     '张寄', '13900009501', '福州市鼓楼区五四路 3 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 4 号', 119.310000, 26.090000,
     '生鲜', 7.00, '冷链', 2.75, 6.00, 3.50, 1.00, 2.00, 12.50,
     'PAID', '2026-12-21 23:31:00', 'SIGNED', '2345', '', 0.00,
     '2026-12-21 23:32:00', '2026-12-21 23:50:00', '2026-12-22 00:10:00', NULL, '2026-12-21 23:30:00'),
    (9403, 'TC9403', 9501, 9503,
     '张寄', '13900009501', '福州市鼓楼区五四路 5 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 6 号', 119.310000, 26.090000,
     '文件', 1.00, '', 1.45, 6.00, 0.00, 0.00, 0.00, 6.00,
     'PAID', '2026-12-22 09:01:00', 'DELIVERING', '3456', '', 0.00,
     '2026-12-22 09:02:00', '2026-12-22 09:20:00', NULL, NULL, '2026-12-22 09:00:00'),
    (9404, 'TC9404', 9501, NULL,
     '张寄', '13900009501', '福州市鼓楼区五四路 7 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 8 号', 119.310000, 26.090000,
     '文件', 1.00, '', 1.45, 6.00, 0.00, 0.00, 0.00, 6.00,
     'UNPAID', NULL, 'WAITING_ACCEPT', '4567', '', 0.00,
     NULL, NULL, NULL, NULL, '2026-12-21 08:00:00'),
    (9405, 'TC9405', 9501, NULL,
     '张寄', '13900009501', '福州市鼓楼区五四路 9 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 10 号', 119.310000, 26.090000,
     '文件', 1.00, '', 1.45, 6.00, 0.00, 0.00, 0.00, 6.00,
     'PAID', '2026-12-22 12:01:00', 'CANCELLED', '5678', '寄件人取消', 0.00,
     NULL, NULL, NULL, '2026-12-22 12:05:00', '2026-12-22 12:00:00'),
    (9406, 'TC9406', 9501, NULL,
     '张寄', '13900009501', '福州市鼓楼区五四路 11 号', 119.300000, 26.080000,
     '李收', '13900009509', '福州市台江区八一七路 12 号', 119.310000, 26.090000,
     '文件', 2.00, '', 1.45, 6.00, 0.00, 0.50, 0.00, 6.50,
     'PAID', '2026-12-22 13:01:00', 'CLOSED', '6789', '', 6.50,
     NULL, NULL, NULL, '2026-12-22 13:31:00', '2026-12-22 13:00:00');
