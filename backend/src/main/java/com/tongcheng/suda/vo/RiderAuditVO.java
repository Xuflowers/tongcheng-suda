package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端骑手审核列表项。
 */
@Data
@Builder
public class RiderAuditVO {

    private Long userId;
    private String phone;
    private String nickname;
    private String realName;
    private String idCard;
    private String healthCertNo;
    private String auditStatus;
    private String auditRemark;
    private Integer acceptEnabled;
    private Integer acceptCount;
    private Integer violationCount;
    private LocalDateTime createTime;
}
