package com.tongcheng.suda.mapper;

import com.tongcheng.suda.dto.RiderOrderDetail;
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

    /** 骑手订单详情：含计价明细与节点时间，不含签收码 */
    RiderOrderDetail selectRiderOrderDetail(@Param("id") Long id);

    /**
     * 抢单：以"待接单 + 已支付 + 尚未有骑手"为前置条件的条件更新，返回影响行数（见 ADR 0003）。
     */
    int acceptById(@Param("id") Long id, @Param("riderId") Long riderId,
                   @Param("acceptTime") LocalDateTime acceptTime);

    /** 取件：已接单 → 配送中，仅本单骑手可操作 */
    int pickupById(@Param("id") Long id, @Param("riderId") Long riderId,
                   @Param("pickupTime") LocalDateTime pickupTime);

    /** 签收：配送中 → 已签收，仅本单骑手且签收码一致时生效 */
    int signById(@Param("id") Long id, @Param("riderId") Long riderId, @Param("signCode") String signCode,
                 @Param("signTime") LocalDateTime signTime);

    /** 骑手自己的订单数量；status 为空时统计已接单与配送中的订单 */
    long countByRider(@Param("riderId") Long riderId, @Param("status") String status);

    /** 骑手自己的订单分页；status 为空时返回已接单与配送中的订单 */
    List<DeliveryOrder> selectByRider(@Param("riderId") Long riderId, @Param("status") String status,
                                      @Param("offset") int offset, @Param("size") int size);

    /** 骑手在指定时间区间内签收的订单数，用于首页"今日已完成" */
    long countSignedBetween(@Param("riderId") Long riderId, @Param("startTime") LocalDateTime startTime,
                            @Param("endTime") LocalDateTime endTime);

    /** 放弃接单：已接单且未取件时退回待接单，清空骑手与接单时间 */
    int abandonById(@Param("id") Long id, @Param("riderId") Long riderId);

    /** 已签收订单的配送费合计，作为骑手收入 */
    java.math.BigDecimal sumSignedFee(@Param("riderId") Long riderId);

    /** 支付时间早于截止时间、仍无人接单的订单 */
    List<Long> selectExpiredIds(@Param("deadline") LocalDateTime deadline, @Param("limit") int limit);

    /** 关闭超时订单：写入关闭时间与应退金额 */
    int closeExpiredById(@Param("id") Long id, @Param("finishTime") LocalDateTime finishTime);
}
