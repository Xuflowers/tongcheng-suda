package com.tongcheng.suda.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 费用试算入参（A10）。
 * 只传坐标与重量，不传地址文本，保证试算与下单使用同一套计算路径。
 */
@Data
public class OrderQuoteDTO {

    @NotNull(message = "请选择取件地点")
    @DecimalMin(value = "-180", message = "取件经度超出范围")
    @DecimalMax(value = "180", message = "取件经度超出范围")
    private BigDecimal pickupLongitude;

    @NotNull(message = "请选择取件地点")
    @DecimalMin(value = "-90", message = "取件纬度超出范围")
    @DecimalMax(value = "90", message = "取件纬度超出范围")
    private BigDecimal pickupLatitude;

    @NotNull(message = "请选择送达地点")
    @DecimalMin(value = "-180", message = "送达经度超出范围")
    @DecimalMax(value = "180", message = "送达经度超出范围")
    private BigDecimal deliveryLongitude;

    @NotNull(message = "请选择送达地点")
    @DecimalMin(value = "-90", message = "送达纬度超出范围")
    @DecimalMax(value = "90", message = "送达纬度超出范围")
    private BigDecimal deliveryLatitude;

    @NotNull(message = "请填写物品重量")
    @DecimalMin(value = "0.1", message = "物品重量至少 0.1 公斤")
    @DecimalMax(value = "100", message = "物品重量不能超过 100 公斤")
    private BigDecimal itemWeight;
}
