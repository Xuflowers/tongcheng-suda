package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 骑手收入与履约概况：收入只统计已签收订单的配送费。
 */
@Data
public class IncomeSummary {

    private BigDecimal income;
    private Integer acceptCount;
    private Integer violationCount;
}
