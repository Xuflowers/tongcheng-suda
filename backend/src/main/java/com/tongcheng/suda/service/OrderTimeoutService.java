package com.tongcheng.suda.service;

import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时关闭：支付后 30 分钟无人抢单的订单自动关闭，并记录应退金额（只记录不真实退款）。
 * 订单状态流转仍以带前置条件的更新完成（见 ADR 0002、0003）。
 */
@Service
public class OrderTimeoutService {

    /** 支付后允许等待抢单的时长（分钟） */
    static final int CLOSE_AFTER_MINUTES = 30;

    /** 单轮最多处理的订单数，剩余订单由下一轮继续处理 */
    static final int BATCH_LIMIT = 200;

    private final DeliveryOrderMapper deliveryOrderMapper;
    private final Clock clock;

    public OrderTimeoutService(DeliveryOrderMapper deliveryOrderMapper, Clock clock) {
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.clock = clock;
    }

    public int closeExpiredOrders() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime deadline = now.minusMinutes(CLOSE_AFTER_MINUTES);
        List<Long> expiredIds = deliveryOrderMapper.selectExpiredIds(deadline, BATCH_LIMIT);
        int closed = 0;
        for (Long orderId : expiredIds) {
            closed += deliveryOrderMapper.closeExpiredById(orderId, now);
        }
        return closed;
    }
}
