package com.tongcheng.suda.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 接单开关入参：1 开启，0 关闭。
 */
@Data
public class AcceptSwitchRequest {

    @NotNull(message = "开关状态不能为空")
    @Min(value = 0, message = "开关状态只能是 0 或 1")
    @Max(value = 1, message = "开关状态只能是 0 或 1")
    private Integer enabled;
}
