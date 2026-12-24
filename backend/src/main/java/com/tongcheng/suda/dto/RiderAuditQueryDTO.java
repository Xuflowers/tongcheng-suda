package com.tongcheng.suda.dto;

import lombok.Data;

/**
 * 骑手审核列表查询条件（A16）。
 */
@Data
public class RiderAuditQueryDTO {

    /** 审核状态筛选：PENDING / APPROVED / REJECTED，为空查全部 */
    private String auditStatus;

    /** 手机号或真实姓名模糊搜索 */
    private String keyword;

    private Integer page = 1;

    private Integer size = 10;

    public int getOffset() {
        int p = page == null || page < 1 ? 1 : page;
        int s = getLimit();
        return (p - 1) * s;
    }

    public int getLimit() {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, 100);
    }
}
