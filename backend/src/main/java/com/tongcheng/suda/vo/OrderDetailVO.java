package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情（A13），返回下单时的全部快照字段。
 */
@Data
@Builder
public class OrderDetailVO {

    private Long id;
    private String orderNo;
    private String status;
    private String payStatus;
    private LocalDateTime payTime;
    private BigDecimal refundAmount;
    private String cancelReason;

    private String pickupContactName;
    private String pickupContactPhone;
    private String pickupAddress;

    private String deliveryContactName;
    private String deliveryContactPhone;
    private String deliveryAddress;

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

    /** 签收码只对寄件人展示，用于告知收件人 */
    private String signCode;

    private Long riderId;
    private String riderName;
    private String riderPhone;

    private LocalDateTime createTime;
    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime signTime;
}
