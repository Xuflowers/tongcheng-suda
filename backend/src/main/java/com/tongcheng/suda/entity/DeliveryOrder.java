package com.tongcheng.suda.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送订单：平台唯一的业务聚合，地址、物品与计价均为下单时的快照（见 ADR 0002、0006）。
 */
@Data
public class DeliveryOrder {

    private Long id;
    private String orderNo;
    private Long senderId;
    private Long riderId;

    private String pickupContactName;
    private String pickupContactPhone;
    private String pickupAddress;
    private BigDecimal pickupLongitude;
    private BigDecimal pickupLatitude;

    private String deliveryContactName;
    private String deliveryContactPhone;
    private String deliveryAddress;
    private BigDecimal deliveryLongitude;
    private BigDecimal deliveryLatitude;

    private String itemType;
    private BigDecimal itemWeight;
    private String itemRemark;

    private BigDecimal distance;
    private BigDecimal totalFee;

    /** 支付状态：UNPAID 未支付 / PAID 已支付 */
    private String payStatus;

    /** 订单状态：WAITING_ACCEPT / ACCEPTED / DELIVERING / SIGNED / CANCELLED / CLOSED */
    private String status;

    private String signCode;
    private LocalDateTime acceptTime;
    private LocalDateTime createTime;
}
