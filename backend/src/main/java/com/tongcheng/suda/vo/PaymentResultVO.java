package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付结果（A14）。
 */
@Data
@Builder
public class PaymentResultVO {

    private Long orderId;
    private String payNo;
    private BigDecimal amount;
    private String payStatus;
    private LocalDateTime payTime;
}
