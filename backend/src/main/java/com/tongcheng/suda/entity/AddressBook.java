package com.tongcheng.suda.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 地址簿实体，对应 address_book 表。
 */
@Data
public class AddressBook {

    private Long id;
    private Long userId;
    private String contactName;
    private String contactPhone;
    private String detailAddress;
    private BigDecimal longitude;
    private BigDecimal latitude;
    /** 1 默认地址，0 普通地址 */
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
