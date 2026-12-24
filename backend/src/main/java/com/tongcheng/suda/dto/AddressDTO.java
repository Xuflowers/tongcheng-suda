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
 * 地址新增/修改入参。
 */
@Data
public class AddressDTO {

    @NotBlank(message = "请输入联系人姓名")
    @Size(max = 50, message = "联系人姓名最长 50 个字符")
    private String contactName;

    @NotBlank(message = "请输入联系电话")
    @Pattern(regexp = "^1\\d{10}$", message = "联系电话格式不正确")
    private String contactPhone;

    @NotBlank(message = "请输入详细地址")
    @Size(max = 200, message = "详细地址最长 200 个字符")
    private String detailAddress;

    @NotNull(message = "请选择地址经度")
    @DecimalMin(value = "-180", message = "经度超出范围")
    @DecimalMax(value = "180", message = "经度超出范围")
    private BigDecimal longitude;

    @NotNull(message = "请选择地址纬度")
    @DecimalMin(value = "-90", message = "纬度超出范围")
    @DecimalMax(value = "90", message = "纬度超出范围")
    private BigDecimal latitude;

    /** 1 设为默认地址，0 或空为普通地址 */
    private Integer isDefault;
}
