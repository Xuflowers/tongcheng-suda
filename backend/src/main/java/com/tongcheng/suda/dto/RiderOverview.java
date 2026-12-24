package com.tongcheng.suda.dto;

import lombok.Data;

/**
 * 骑手首页数字卡片：待取件（已接单未取件）、配送中、今日已完成（今日签收）。
 */
@Data
public class RiderOverview {

    private long toPickup;
    private long delivering;
    private long todaySigned;
}
