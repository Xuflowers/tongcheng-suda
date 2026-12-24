package com.tongcheng.suda.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 计价结果，由 #12（F10）的 PricingService 产出。
 * 字段与 SPEC F10 契约一致，订单落库时逐项保存，构成价格快照（ADR 0006）。
 */
@Data
@Builder
public class PricingResult {

    /** 估算里程（公里）= Haversine 直线距离 × 1.3 */
    private BigDecimal distance;
    private BigDecimal baseFee;
    private BigDecimal distanceFee;
    private BigDecimal weightFee;
    private BigDecimal nightFee;
    private BigDecimal totalFee;
}
