package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.DeliveryOrder;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单持久层接口，SQL 全部写在 DeliveryOrderMapper.xml 中（见 ADR 0001）。
 */
public interface DeliveryOrderMapper {

    long countPool();

    List<DeliveryOrder> selectPool(@Param("offset") int offset, @Param("size") int size,
                                   @Param("sort") String sort);

    DeliveryOrder selectById(@Param("id") Long id);

    /**
     * 抢单：以"待接单 + 已支付 + 尚未有骑手"为前置条件的条件更新，返回影响行数（见 ADR 0003）。
     */
    int acceptById(@Param("id") Long id, @Param("riderId") Long riderId,
                   @Param("acceptTime") LocalDateTime acceptTime);
}
