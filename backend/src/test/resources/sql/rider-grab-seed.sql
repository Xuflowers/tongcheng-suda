DELETE FROM delivery_order WHERE id BETWEEN 9000 AND 9999;
DELETE FROM rider_profile WHERE id BETWEEN 9000 AND 9999;
DELETE FROM `user` WHERE id BETWEEN 9000 AND 9999;

INSERT INTO `user` (id, phone, password, nickname, role, status) VALUES
    (9001, '13900009001', 'x', '审核通过骑手', 'RIDER', 1),
    (9002, '13900009002', 'x', '待审核骑手', 'RIDER', 1),
    (9003, '13900009003', 'x', '寄件人', 'USER', 1),
    (9004, '13900009004', 'x', '关闭接单骑手', 'RIDER', 1),
    (9005, '13900009006', 'x', '另一审核通过骑手', 'RIDER', 1);

INSERT INTO rider_profile (id, user_id, real_name, id_card, audit_status, accept_enabled, accept_count, violation_count) VALUES
    (9001, 9001, '骑手甲', '350100199001010011', 'APPROVED', 1, 0, 0),
    (9002, 9002, '骑手乙', '350100199001010022', 'PENDING', 0, 0, 0),
    (9004, 9004, '骑手丙', '350100199001010033', 'APPROVED', 0, 0, 0),
    (9005, 9005, '骑手丁', '350100199001010044', 'APPROVED', 1, 0, 0);

INSERT INTO delivery_order (id, order_no, sender_id, rider_id,
    pickup_contact_name, pickup_contact_phone, pickup_address, pickup_longitude, pickup_latitude,
    delivery_contact_name, delivery_contact_phone, delivery_address, delivery_longitude, delivery_latitude,
    item_type, item_weight, distance, base_fee, total_fee, pay_status, status, sign_code,
    accept_time, sign_time)
VALUES
    (9101, 'TC9101', 9003, NULL,
     '张寄', '13900009003', '福州市鼓楼区五四路 1 号', 119.300000, 26.080000,
     '李收', '13900009005', '福州市台江区八一七路 2 号', 119.310000, 26.090000,
     '文件', 2.00, 1.45, 6.00, 6.00, 'PAID', 'WAITING_ACCEPT', '1234', NULL, NULL),
    (9102, 'TC9102', 9003, NULL,
     '张寄', '13900009003', '福州市鼓楼区五四路 3 号', 119.300000, 26.080000,
     '李收', '13900009005', '福州市台江区八一七路 4 号', 119.310000, 26.090000,
     '文件', 1.00, 1.45, 6.00, 6.00, 'UNPAID', 'WAITING_ACCEPT', '2345', NULL, NULL),
    (9103, 'TC9103', 9003, 9001,
     '张寄', '13900009003', '福州市鼓楼区五四路 5 号', 119.300000, 26.080000,
     '李收', '13900009005', '福州市台江区八一七路 6 号', 119.310000, 26.090000,
     '文件', 1.00, 1.45, 6.00, 6.00, 'PAID', 'ACCEPTED', '3456', NOW(), NULL),
    (9104, 'TC9104', 9003, 9001,
     '张寄', '13900009003', '福州市鼓楼区五四路 7 号', 119.300000, 26.080000,
     '李收', '13900009005', '福州市台江区八一七路 8 号', 119.310000, 26.090000,
     '生鲜', 3.00, 2.10, 6.00, 6.00, 'PAID', 'DELIVERING', '4567', NOW(), NULL),
    (9105, 'TC9105', 9003, 9001,
     '张寄', '13900009003', '福州市鼓楼区五四路 9 号', 119.300000, 26.080000,
     '李收', '13900009005', '福州市台江区八一七路 10 号', 119.310000, 26.090000,
     '文件', 1.00, 1.45, 6.00, 10.00, 'PAID', 'SIGNED', '5678', NOW(), NOW());
