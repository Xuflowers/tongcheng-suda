package com.tongcheng.suda.dto;

import lombok.Data;

/**
 * 骑手资料视图：只暴露工作台需要的字段，不回传身份证号等敏感信息。
 */
@Data
public class RiderProfileView {

    private String realName;
    private String healthCertNo;
    private String auditStatus;
    private String auditRemark;
    private Integer acceptEnabled;
}
