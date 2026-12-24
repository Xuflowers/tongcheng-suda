package com.tongcheng.suda.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 统计看板总览：当日按下单时间归属，收入只统计已签收订单。
 */
@Data
public class StatsOverview {

    private LocalDate date;
    private long orderCount;
    private long signedCount;

    /** 完成率 = 已签收订单数 ÷ 订单量，保留 4 位小数；分母为 0 时返回 0 */
    private BigDecimal completionRate;

    private BigDecimal signedFeeTotal;
    private List<RiderRankItem> riderRanking;
}
