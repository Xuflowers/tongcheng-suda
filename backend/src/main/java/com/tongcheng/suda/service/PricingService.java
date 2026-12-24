package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.PricingResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计价服务契约（SPEC F10）。
 *
 * <p>由 #12 实现，调用方：下单试算与创建订单（#5）。
 * 契约冻结，实现方不得改动方法签名与返回字段；如需扩展，先改 SPEC 再改代码。
 */
public interface PricingService {

    /**
     * 按当前计价规则计算一次配送的费用。
     *
     * @param pickupLng   取件经度
     * @param pickupLat   取件纬度
     * @param deliveryLng 送达经度
     * @param deliveryLat 送达纬度
     * @param weightKg    物品重量（公斤）
     * @param orderTime   下单时间，用于判断夜间加价
     */
    PricingResult calculate(BigDecimal pickupLng, BigDecimal pickupLat,
                            BigDecimal deliveryLng, BigDecimal deliveryLat,
                            BigDecimal weightKg, LocalDateTime orderTime);
}
