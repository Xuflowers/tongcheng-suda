package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 取消订单结果（A15）。
 */
@Data
@Builder
public class OrderCancelVO {

    private Long orderId;
    private String status;
    /** 应退金额，只记录不发起真实退款（ADR 0005） */
    private BigDecimal refundAmount;
}
