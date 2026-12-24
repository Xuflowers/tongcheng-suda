package com.tongcheng.suda.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骑手资质：与账号一对一的扩展表，审核状态与接单开关共同决定骑手能否抢单。
 */
@Data
public class RiderProfile {

    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String healthCertNo;

    /** 审核状态：PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回 */
    private String auditStatus;

    private String auditRemark;

    /** 接单开关：1 开启，0 关闭 */
    private Integer acceptEnabled;

    private Integer acceptCount;
    private Integer violationCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
