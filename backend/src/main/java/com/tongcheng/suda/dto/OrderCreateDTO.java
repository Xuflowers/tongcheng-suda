package com.tongcheng.suda.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单入参（A11）。
 * 地址以快照形式随订单保存，不引用地址簿记录，避免地址簿后续变更加影响历史订单。
 */
@Data
public class OrderCreateDTO {

    @NotBlank(message = "请填写取件联系人")
    @Size(max = 50, message = "取件联系人最长 50 个字符")
    private String pickupContactName;

    @NotBlank(message = "请填写取件联系电话")
    @Pattern(regexp = "^1\\d{10}$", message = "取件联系电话格式不正确")
    private String pickupContactPhone;

    @NotBlank(message = "请填写取件地址")
    @Size(max = 200, message = "取件地址最长 200 个字符")
    private String pickupAddress;

    @NotNull(message = "请选择取件地点")
    private BigDecimal pickupLongitude;

    @NotNull(message = "请选择取件地点")
    private BigDecimal pickupLatitude;

    @NotBlank(message = "请填写收件联系人")
    @Size(max = 50, message = "收件联系人最长 50 个字符")
    private String deliveryContactName;

    @NotBlank(message = "请填写收件联系电话")
    @Pattern(regexp = "^1\\d{10}$", message = "收件联系电话格式不正确")
    private String deliveryContactPhone;

    @NotBlank(message = "请填写送达地址")
    @Size(max = 200, message = "送达地址最长 200 个字符")
    private String deliveryAddress;

    @NotNull(message = "请选择送达地点")
    private BigDecimal deliveryLongitude;

    @NotNull(message = "请选择送达地点")
    private BigDecimal deliveryLatitude;

    @NotBlank(message = "请选择物品类型")
    @Size(max = 50, message = "物品类型最长 50 个字符")
    private String itemType;

    @NotNull(message = "请填写物品重量")
    @DecimalMin(value = "0.1", message = "物品重量至少 0.1 公斤")
    @DecimalMax(value = "100", message = "物品重量不能超过 100 公斤")
    private BigDecimal itemWeight;

    @Size(max = 500, message = "物品备注最长 500 个字符")
    private String itemRemark;

    @Size(max = 255, message = "物品照片地址过长")
    private String itemPhoto;
}
