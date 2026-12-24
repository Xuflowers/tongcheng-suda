package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计价入参：下单侧（寄件人）在试算与创建订单时传入的取送坐标、物品重量与下单时刻。
 */
@Data
public class PricingCommand {

    /** 取件经度 */
    private BigDecimal pickupLongitude;

    /** 取件纬度 */
    private BigDecimal pickupLatitude;

    /** 送达经度 */
    private BigDecimal deliveryLongitude;

    /** 送达纬度 */
    private BigDecimal deliveryLatitude;

    /** 物品重量（公斤） */
    private BigDecimal itemWeight;

    /** 下单时刻，用于判定是否处于夜间时段 */
    private LocalDateTime orderTime;
}
