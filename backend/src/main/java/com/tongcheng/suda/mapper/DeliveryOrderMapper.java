package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.DeliveryOrder;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单持久层接口。
 * 注意：状态流转统一走带前置状态条件的 update，禁止普通 update 直接改 status（ADR 0003）。
 */
public interface DeliveryOrderMapper {

    int insert(DeliveryOrder order);

    DeliveryOrder selectById(@Param("id") Long id);

    DeliveryOrder selectByOrderNo(@Param("orderNo") String orderNo);

    int countByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 标记已支付，前置条件 pay_status='UNPAID'，返回 0 表示已被支付过。
     */
    int markPaid(@Param("id") Long id, @Param("payTime") LocalDateTime payTime);

    /**
     * 取消订单，前置条件 status='WAITING_ACCEPT'，返回 0 表示状态已变。
     */
    int markCancelled(@Param("id") Long id,
                      @Param("refundAmount") BigDecimal refundAmount,
                      @Param("cancelReason") String cancelReason,
                      @Param("finishTime") LocalDateTime finishTime);
}
