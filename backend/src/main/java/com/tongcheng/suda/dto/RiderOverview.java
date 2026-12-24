package com.tongcheng.suda.dto;

import lombok.Data;

/**
 * 骑手首页数字卡片：已接单（待取件）、配送中、今日已签收。
 */
@Data
public class RiderOverview {

    private long toPickup;
    private long delivering;
    private long todaySigned;
}
