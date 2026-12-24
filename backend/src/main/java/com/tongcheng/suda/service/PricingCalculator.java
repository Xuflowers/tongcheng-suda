package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.PricingCommand;
import com.tongcheng.suda.dto.PricingQuote;
import com.tongcheng.suda.entity.PricingRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 四段计价纯函数：起步价（含起步里程）+ 超额里程 + 超重 + 夜间加价。
 * 不读库、不依赖 Spring，便于单独验证边界（见 ADR 0006）。
 */
public final class PricingCalculator {

    private static final int SCALE = 2;
    private static final BigDecimal ZERO_FEE = new BigDecimal("0.00");

    private PricingCalculator() {
    }

    public static PricingQuote quote(PricingRule rule, PricingCommand command) {
        BigDecimal distance = DistanceCalculator.calculate(
                command.getPickupLongitude(), command.getPickupLatitude(),
                command.getDeliveryLongitude(), command.getDeliveryLatitude());
        return calculate(rule, distance, command.getItemWeight(), command.getOrderTime());
    }

    public static PricingQuote calculate(PricingRule rule, BigDecimal distance,
                                         BigDecimal weight, LocalDateTime orderTime) {
        BigDecimal distanceFee = scale(over(distance, rule.getBaseDistance()).multiply(rule.getPerKmFee()));
        BigDecimal weightFee = scale(over(weight, rule.getFreeWeight()).multiply(rule.getPerKgFee()));
        BigDecimal nightFee = isNight(orderTime.toLocalTime(), rule.getNightStart(), rule.getNightEnd())
                ? scale(rule.getNightFee())
                : ZERO_FEE;
        BigDecimal baseFee = scale(rule.getBaseFee());

        PricingQuote quote = new PricingQuote();
        quote.setDistance(scale(distance));
        quote.setBaseFee(baseFee);
        quote.setDistanceFee(distanceFee);
        quote.setWeightFee(weightFee);
        quote.setNightFee(nightFee);
        quote.setTotalFee(baseFee.add(distanceFee).add(weightFee).add(nightFee).setScale(SCALE, RoundingMode.HALF_UP));
        return quote;
    }

    /** 超出阈值的部分，未超出则为 0 */
    private static BigDecimal over(BigDecimal value, BigDecimal threshold) {
        return value.subtract(threshold).max(BigDecimal.ZERO);
    }

    /** 夜间时段允许跨零点：开始时刻包含、结束时刻排除；起止相同视为没有夜间时段 */
    private static boolean isNight(LocalTime time, String nightStart, String nightEnd) {
        LocalTime start = LocalTime.parse(nightStart);
        LocalTime end = LocalTime.parse(nightEnd);
        if (start.equals(end)) {
            return false;
        }
        if (start.isBefore(end)) {
            return !time.isBefore(start) && time.isBefore(end);
        }
        return !time.isBefore(start) || time.isBefore(end);
    }

    private static BigDecimal scale(BigDecimal amount) {
        return amount.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
