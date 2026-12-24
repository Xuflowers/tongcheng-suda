package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的订单列表项（A12）。
 */
@Data
@Builder
public class OrderListVO {

    private Long id;
    private String orderNo;
    private String pickupAddress;
    private String deliveryAddress;
    private String itemType;
    private BigDecimal itemWeight;
    private BigDecimal totalFee;
    private String payStatus;
    private String status;
    private LocalDateTime createTime;
}
