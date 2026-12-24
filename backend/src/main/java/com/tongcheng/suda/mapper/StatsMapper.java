package com.tongcheng.suda.mapper;

import com.tongcheng.suda.dto.RiderRankItem;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计看板持久层接口，SQL 全部写在 StatsMapper.xml 中（见 ADR 0001）。
 */
public interface StatsMapper {

    long countOrders(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    long countSignedOrders(@Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime);

    BigDecimal sumSignedFee(@Param("startTime") LocalDateTime startTime,
                            @Param("endTime") LocalDateTime endTime);

    List<RiderRankItem> selectRiderRanking(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime,
                                           @Param("limit") int limit);
}
