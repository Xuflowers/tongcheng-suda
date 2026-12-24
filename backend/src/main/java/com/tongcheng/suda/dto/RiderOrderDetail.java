package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手侧订单详情：含联系方式、计价四段明细与各节点时间。
 * 签收码只有收件人知道，骑手详情同样不下发。
 */
@Data
public class RiderOrderDetail {

    private Long id;
    private String orderNo;
    private Long riderId;
    private String status;
    private String payStatus;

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

    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime signTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
}
