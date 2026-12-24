package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.DeliveryOrder;
import org.apache.ibatis.annotations.Param;

/**
 * 订单持久层接口。
 * 注意：状态流转统一走带前置状态条件的 update，禁止普通 update 直接改 status（ADR 0003）。
 */
public interface DeliveryOrderMapper {

    int insert(DeliveryOrder order);

    DeliveryOrder selectById(@Param("id") Long id);

    DeliveryOrder selectByOrderNo(@Param("orderNo") String orderNo);

    int countByOrderNo(@Param("orderNo") String orderNo);
}
