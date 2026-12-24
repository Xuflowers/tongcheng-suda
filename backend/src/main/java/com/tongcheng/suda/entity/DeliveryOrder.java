package com.tongcheng.suda.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送订单实体，对应 delivery_order 表，是平台唯一业务聚合（ADR 0002）。
 * 地址、物品、价格均为下单时快照，后续主数据变化不影响已创建订单。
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
    private String itemPhoto;

    private BigDecimal distance;
    private BigDecimal baseFee;
    private BigDecimal distanceFee;
    private BigDecimal weightFee;
    private BigDecimal nightFee;
    private BigDecimal totalFee;

    /** UNPAID / PAID */
    private String payStatus;
    private LocalDateTime payTime;
    private BigDecimal refundAmount;

    /** WAITING_ACCEPT / ACCEPTED / DELIVERING / SIGNED / CANCELLED / CLOSED */
    private String status;
    private String signCode;
    private String cancelReason;
    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime signTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
