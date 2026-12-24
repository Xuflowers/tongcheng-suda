DELETE FROM delivery_order WHERE id BETWEEN 9200 AND 9299;
DELETE FROM `user` WHERE id BETWEEN 9300 AND 9399;

INSERT INTO `user` (id, phone, password, nickname, role, status) VALUES
    (9301, '13900009301', 'x', '寄件人', 'USER', 1);

INSERT INTO delivery_order (id, order_no, sender_id, rider_id,
    pickup_contact_name, pickup_contact_phone, pickup_address, pickup_longitude, pickup_latitude,
    delivery_contact_name, delivery_contact_phone, delivery_address, delivery_longitude, delivery_latitude,
    item_type, item_weight, distance, base_fee, total_fee, pay_status, pay_time, status, sign_code)
VALUES
    (9201, 'TC9201', 9301, NULL,
     '张寄', '13900009301', '福州市鼓楼区五四路 1 号', 119.300000, 26.080000,
     '李收', '13900009302', '福州市台江区八一七路 2 号', 119.310000, 26.090000,
     '文件', 2.00, 1.45, 6.00, 8.00, 'PAID', '2026-12-25 11:00:00', 'WAITING_ACCEPT', '1234'),
    (9202, 'TC9202', 9301, NULL,
     '张寄', '13900009301', '福州市鼓楼区五四路 3 号', 119.300000, 26.080000,
     '李收', '13900009302', '福州市台江区八一七路 4 号', 119.310000, 26.090000,
     '文件', 1.00, 1.45, 6.00, 6.00, 'PAID', '2026-12-25 11:45:00', 'WAITING_ACCEPT', '2345'),
    (9203, 'TC9203', 9301, 9001,
     '张寄', '13900009301', '福州市鼓楼区五四路 5 号', 119.300000, 26.080000,
     '李收', '13900009302', '福州市台江区八一七路 6 号', 119.310000, 26.090000,
     '文件', 1.00, 1.45, 6.00, 6.00, 'PAID', '2026-12-25 11:00:00', 'ACCEPTED', '3456');
