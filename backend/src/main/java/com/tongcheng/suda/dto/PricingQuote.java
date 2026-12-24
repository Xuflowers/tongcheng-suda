package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 一次计价的完整结果：估算里程与四段费用明细，下单时整体快照到订单上（见 ADR 0006）。
 */
@Data
public class PricingQuote {

    /** 估算里程（公里） */
    private BigDecimal distance;

    /** 起步价 */
    private BigDecimal baseFee;

    /** 里程费 */
    private BigDecimal distanceFee;

    /** 超重费 */
    private BigDecimal weightFee;

    /** 夜间加价 */
    private BigDecimal nightFee;

    /** 配送费总额 */
    private BigDecimal totalFee;
}
