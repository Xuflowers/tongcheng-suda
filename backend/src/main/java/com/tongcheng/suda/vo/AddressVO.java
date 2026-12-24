package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 地址簿返回体。
 */
@Data
@Builder
public class AddressVO {

    private Long id;
    private String contactName;
    private String contactPhone;
    private String detailAddress;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer isDefault;
}
