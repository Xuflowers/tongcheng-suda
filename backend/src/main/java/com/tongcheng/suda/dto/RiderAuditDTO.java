package com.tongcheng.suda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 骑手审核入参（A17）。
 */
@Data
public class RiderAuditDTO {

    /** true 通过，false 驳回 */
    @NotNull(message = "请选择审核结果")
    private Boolean approved;

    /** 审核备注，驳回时必填 */
    @Size(max = 200, message = "审核备注最长 200 个字符")
    private String remark;
}
