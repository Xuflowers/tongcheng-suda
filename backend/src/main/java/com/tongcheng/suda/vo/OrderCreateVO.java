package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单返回体（A11）。
 * 签收码随订单返回给寄件人，用于告知收件人签收。
 */
@Data
@Builder
public class OrderCreateVO {

    private Long orderId;
    private String orderNo;
    private BigDecimal totalFee;
    private String signCode;
    private String payStatus;
    private String status;
}
