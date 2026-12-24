package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 费用试算结果（A10）。
 */
@Data
@Builder
public class OrderQuoteVO {

    private BigDecimal distance;
    private BigDecimal baseFee;
    private BigDecimal distanceFee;
    private BigDecimal weightFee;
    private BigDecimal nightFee;
    private BigDecimal totalFee;
}
