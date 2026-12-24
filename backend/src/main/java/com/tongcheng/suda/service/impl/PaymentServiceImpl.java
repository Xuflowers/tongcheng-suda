package com.tongcheng.suda.service.impl;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.entity.DeliveryOrder;
import com.tongcheng.suda.entity.PaymentRecord;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.mapper.PaymentRecordMapper;
import com.tongcheng.suda.service.PaymentService;
import com.tongcheng.suda.vo.PaymentResultVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 模拟支付实现。
 * 幂等由两层保证：payment_record.order_id 唯一索引 + 订单状态条件更新。
 * 只允许寄件人本人支付自己的订单。
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private static final String PAY_UNPAID = "UNPAID";
    private static final String PAY_PAID = "PAID";
    private static final String PAY_TYPE_MOCK = "MOCK";

    private final DeliveryOrderMapper deliveryOrderMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    public PaymentServiceImpl(DeliveryOrderMapper deliveryOrderMapper,
                              PaymentRecordMapper paymentRecordMapper) {
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.paymentRecordMapper = paymentRecordMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentResultVO pay(Long orderId) {
        DeliveryOrder order = deliveryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getSenderId().equals(UserContext.requireUserId())) {
            throw new BusinessException(403, "只能支付自己的订单");
        }
        // 已支付直接返回首次结果，保证重复点击、重复回调不会二次扣款
        if (PAY_PAID.equals(order.getPayStatus())) {
            return buildResult(order, paymentRecordMapper.selectByOrderId(orderId));
        }
        if (!PAY_UNPAID.equals(order.getPayStatus())) {
            throw new BusinessException(409, "当前支付状态不可支付");
        }

        LocalDateTime now = LocalDateTime.now();
        PaymentRecord record = new PaymentRecord();
        record.setPayNo(generatePayNo());
        record.setOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setAmount(order.getTotalFee());
        record.setPayType(PAY_TYPE_MOCK);
        record.setPayTime(now);
        try {
            paymentRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            // 并发下另一请求已写入流水，按已支付返回
            return buildResult(order, paymentRecordMapper.selectByOrderId(orderId));
        }

        int updated = deliveryOrderMapper.markPaid(orderId, now);
        if (updated == 0) {
            // 状态已被并发请求改掉，流水已存在，按已支付返回
            return buildResult(order, paymentRecordMapper.selectByOrderId(orderId));
        }
        order.setPayStatus(PAY_PAID);
        order.setPayTime(now);
        return buildResult(order, record);
    }

    private PaymentResultVO buildResult(DeliveryOrder order, PaymentRecord record) {
        return PaymentResultVO.builder()
                .orderId(order.getId())
                .payNo(record == null ? null : record.getPayNo())
                .amount(record == null ? order.getTotalFee() : record.getAmount())
                .payStatus(order.getPayStatus())
                .payTime(record == null ? order.getPayTime() : record.getPayTime())
                .build();
    }

    /** 支付流水号：PAY + 14 位时间 + 6 位随机 */
    private String generatePayNo() {
        return "PAY" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }
}
