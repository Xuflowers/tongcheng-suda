package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手侧的订单摘要：抢单大厅与抢单结果只暴露接单所需信息，
 * 不包含签收码与收件人联系方式（签收码只有收件人知道）。
 */
@Data
public class OrderSummary {

    private Long id;
    private String orderNo;
    private String pickupAddress;
    private String deliveryAddress;
    private String itemType;
    private BigDecimal itemWeight;
    private BigDecimal distance;
    private BigDecimal totalFee;
    private String status;
    private Long riderId;
    private LocalDateTime createTime;
}
