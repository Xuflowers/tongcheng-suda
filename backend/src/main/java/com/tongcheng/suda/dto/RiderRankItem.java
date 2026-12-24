package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 骑手排行榜行：当日已签收订单数与配送费合计，按单量降序。
 */
@Data
public class RiderRankItem {

    private Long riderId;
    private String riderName;
    private Long orderCount;
    private BigDecimal feeTotal;
}
