package com.tongcheng.suda.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计价规则：单行配置，仅影响其后创建的订单（见 ADR 0006）。
 */
@Data
public class PricingRule {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    /** 起步价（元） */
    @NotNull(message = "起步价不能为空")
    @DecimalMin(value = "0.00", message = "起步价不能为负数")
    @DecimalMax(value = "99999999.99", message = "起步价超出范围")
    private BigDecimal baseFee;

    /** 起步价包含里程（公里） */
    @NotNull(message = "起步里程不能为空")
    @DecimalMin(value = "0.01", message = "起步里程必须大于 0")
    @DecimalMax(value = "999.99", message = "起步里程超出范围")
    private BigDecimal baseDistance;

    /** 超出起步里程后每公里单价（元） */
    @NotNull(message = "里程单价不能为空")
    @DecimalMin(value = "0.00", message = "里程单价不能为负数")
    @DecimalMax(value = "99999999.99", message = "里程单价超出范围")
    private BigDecimal perKmFee;

    /** 免费重量（公斤） */
    @NotNull(message = "免费重量不能为空")
    @DecimalMin(value = "0.00", message = "免费重量不能为负数")
    @DecimalMax(value = "999.99", message = "免费重量超出范围")
    private BigDecimal freeWeight;

    /** 超出免费重量后每公斤单价（元） */
    @NotNull(message = "超重单价不能为空")
    @DecimalMin(value = "0.00", message = "超重单价不能为负数")
    @DecimalMax(value = "99999999.99", message = "超重单价超出范围")
    private BigDecimal perKgFee;

    /** 夜间时段开始，HH:mm */
    @NotBlank(message = "夜间时段开始时间不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "夜间时段开始时间格式应为 HH:mm")
    private String nightStart;

    /** 夜间时段结束，HH:mm */
    @NotBlank(message = "夜间时段结束时间不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "夜间时段结束时间格式应为 HH:mm")
    private String nightEnd;

    /** 夜间加价（元） */
    @NotNull(message = "夜间加价不能为空")
    @DecimalMin(value = "0.00", message = "夜间加价不能为负数")
    @DecimalMax(value = "99999999.99", message = "夜间加价超出范围")
    private BigDecimal nightFee;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime updateTime;
}
