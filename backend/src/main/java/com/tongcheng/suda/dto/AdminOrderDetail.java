package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端订单详情：在订单快照基础上补充计价四段明细与全部节点时间，供纠纷处理使用。
 */
@Data
public class AdminOrderDetail {

    private Long id;
    private String orderNo;
    private Long senderId;
    private String senderPhone;
    private Long riderId;
    private String riderName;

    private String pickupContactName;
    private String pickupContactPhone;
    private String pickupAddress;
    private String deliveryContactName;
    private String deliveryContactPhone;
    private String deliveryAddress;

    private String itemType;
    private BigDecimal itemWeight;
    private String itemRemark;

    private BigDecimal distance;
    private BigDecimal baseFee;
    private BigDecimal distanceFee;
    private BigDecimal weightFee;
    private BigDecimal nightFee;
    private BigDecimal totalFee;

    private String payStatus;
    private LocalDateTime payTime;
    private String status;
    private String signCode;
    private String cancelReason;
    private BigDecimal refundAmount;

    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime signTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
}
