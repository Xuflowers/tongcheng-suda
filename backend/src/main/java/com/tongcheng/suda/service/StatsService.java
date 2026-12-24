package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.StatsOverview;
import com.tongcheng.suda.mapper.StatsMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 统计看板：当日按下单时间归属，完成率与配送费只认已签收订单。
 */
@Service
public class StatsService {

    private static final int RATE_SCALE = 4;
    private static final int RANKING_LIMIT = 10;

    private final StatsMapper statsMapper;
    private final Clock clock;

    public StatsService(StatsMapper statsMapper, Clock clock) {
        this.statsMapper = statsMapper;
        this.clock = clock;
    }

    public StatsOverview overview(LocalDate date) {
        LocalDate day = date == null ? LocalDate.now(clock) : date;
        LocalDateTime startTime = day.atStartOfDay();
        LocalDateTime endTime = day.plusDays(1).atStartOfDay();

        long orderCount = statsMapper.countOrders(startTime, endTime);
        long signedCount = statsMapper.countSignedOrders(startTime, endTime);
        BigDecimal signedFeeTotal = statsMapper.sumSignedFee(startTime, endTime);

        StatsOverview overview = new StatsOverview();
        overview.setDate(day);
        overview.setOrderCount(orderCount);
        overview.setSignedCount(signedCount);
        overview.setCompletionRate(completionRate(signedCount, orderCount));
        overview.setSignedFeeTotal(signedFeeTotal == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : signedFeeTotal);
        overview.setRiderRanking(statsMapper.selectRiderRanking(startTime, endTime, RANKING_LIMIT));
        return overview;
    }

    /** 完成率 = 已签收订单数 ÷ 订单量；分母为 0 时返回 0 */
    private BigDecimal completionRate(long signedCount, long orderCount) {
        if (orderCount == 0) {
            return BigDecimal.ZERO.setScale(RATE_SCALE, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(signedCount)
                .divide(BigDecimal.valueOf(orderCount), RATE_SCALE, RoundingMode.HALF_UP);
    }
}
