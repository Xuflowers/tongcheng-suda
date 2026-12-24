package com.tongcheng.suda.dto;

import lombok.Data;

/**
 * 我的订单查询条件（A12）。
 */
@Data
public class OrderQueryDTO {

    /** 订单状态筛选，为空查全部 */
    private String status;

    private Integer page = 1;

    private Integer size = 10;

    public int getOffset() {
        int p = page == null || page < 1 ? 1 : page;
        return (p - 1) * getLimit();
    }

    public int getLimit() {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, 50);
    }
}
