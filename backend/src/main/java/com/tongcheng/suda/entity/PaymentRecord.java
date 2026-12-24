package com.tongcheng.suda.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付流水实体，对应 payment_record 表。
 * order_id 上有唯一索引，从数据库层面保证一个订单只有一条流水（支付幂等）。
 */
@Data
public class PaymentRecord {

    private Long id;
    private String payNo;
    private Long orderId;
    private String orderNo;
    private BigDecimal amount;
    /** 目前只有 MOCK 模拟支付 */
    private String payType;
    private LocalDateTime payTime;
}
