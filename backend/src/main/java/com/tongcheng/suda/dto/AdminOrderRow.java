package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端订单列表行：附带寄件人手机号与骑手姓名，便于按人定位问题订单。
 */
@Data
public class AdminOrderRow {

    private Long id;
    private String orderNo;
    private Long senderId;
    private String senderPhone;
    private Long riderId;
    private String riderName;
    private String status;
    private String payStatus;
    private BigDecimal totalFee;
    private String pickupAddress;
    private String deliveryAddress;
    private LocalDateTime createTime;
}
