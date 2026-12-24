package com.tongcheng.suda.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骑手资质实体，对应 rider_profile 表，与账号表 1:1。
 */
@Data
public class RiderProfile {

    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String healthCertNo;
    /** PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回 */
    private String auditStatus;
    private String auditRemark;
    /** 1 开启接单，0 暂停接单 */
    private Integer acceptEnabled;
    private Integer acceptCount;
    private Integer violationCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
