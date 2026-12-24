package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.PricingCommand;
import com.tongcheng.suda.dto.PricingQuote;
import com.tongcheng.suda.entity.PricingRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 四段计价纯函数测试：起步价 + 超额里程 + 超重 + 夜间加价，金额两位小数四舍五入（见 ADR 0006）。
 */
class PricingCalculatorTest {

    private static final LocalDateTime DAYTIME = LocalDateTime.of(2026, 12, 24, 12, 0);
    private static final LocalDateTime NIGHT = LocalDateTime.of(2026, 12, 24, 23, 30);

    private PricingRule rule() {
        PricingRule rule = new PricingRule();
        rule.setBaseFee(new BigDecimal("6.00"));
        rule.setBaseDistance(new BigDecimal("3.00"));
        rule.setPerKmFee(new BigDecimal("2.00"));
        rule.setFreeWeight(new BigDecimal("5.00"));
        rule.setPerKgFee(new BigDecimal("1.00"));
        rule.setNightStart("22:00");
        rule.setNightEnd("06:00");
        rule.setNightFee(new BigDecimal("3.00"));
        return rule;
    }

    @Test
    @DisplayName("起步里程内、未超重、白天只收起步价")
    void withinBaseDistanceAndWeightCostsBaseFeeOnly() {
        PricingQuote quote = PricingCalculator.calculate(rule(), new BigDecimal("2.00"), new BigDecimal("3.00"), DAYTIME);

        assertEquals(new BigDecimal("2.00"), quote.getDistance());
        assertEquals(new BigDecimal("6.00"), quote.getBaseFee());
        assertEquals(new BigDecimal("0.00"), quote.getDistanceFee());
        assertEquals(new BigDecimal("0.00"), quote.getWeightFee());
        assertEquals(new BigDecimal("0.00"), quote.getNightFee());
        assertEquals(new BigDecimal("6.00"), quote.getTotalFee());
    }

    @Test
    @DisplayName("超里程、超重、夜间跨零点四段费用叠加")
    void allFourSegmentsAccumulate() {
        PricingQuote quote = PricingCalculator.calculate(rule(), new BigDecimal("10.00"), new BigDecimal("8.00"), NIGHT);

        // (10 - 3) × 2.00 = 14.00；(8 - 5) × 1.00 = 3.00；夜间 3.00；合计 26.00
        assertEquals(new BigDecimal("14.00"), quote.getDistanceFee());
        assertEquals(new BigDecimal("3.00"), quote.getWeightFee());
        assertEquals(new BigDecimal("3.00"), quote.getNightFee());
        assertEquals(new BigDecimal("26.00"), quote.getTotalFee());
    }

    @Test
    @DisplayName("里程恰好等于起步里程、重量恰好等于免费重量时不加价")
    void exactThresholdsAddNothing() {
        PricingQuote quote = PricingCalculator.calculate(
                rule(), new BigDecimal("3.00"), new BigDecimal("5.00"), LocalDateTime.of(2026, 12, 24, 6, 0));

        assertEquals(new BigDecimal("0.00"), quote.getDistanceFee());
        assertEquals(new BigDecimal("0.00"), quote.getWeightFee());
        assertEquals(new BigDecimal("0.00"), quote.getNightFee());
        assertEquals(new BigDecimal("6.00"), quote.getTotalFee());
    }

    @Test
    @DisplayName("夜间时段按开始时刻包含、结束时刻排除")
    void nightWindowIsStartInclusiveEndExclusive() {
        PricingQuote atStart = PricingCalculator.calculate(
                rule(), new BigDecimal("2.00"), new BigDecimal("3.00"), LocalDateTime.of(2026, 12, 24, 22, 0));
        PricingQuote beforeEnd = PricingCalculator.calculate(
                rule(), new BigDecimal("2.00"), new BigDecimal("3.00"), LocalDateTime.of(2026, 12, 24, 5, 59));

        assertEquals(new BigDecimal("3.00"), atStart.getNightFee());
        assertEquals(new BigDecimal("3.00"), beforeEnd.getNightFee());
    }

    @Test
    @DisplayName("分段金额按两位小数四舍五入后合计")
    void segmentFeesRoundHalfUp() {
        PricingRule rule = rule();
        rule.setPerKmFee(new BigDecimal("1.33"));
        rule.setPerKgFee(new BigDecimal("1.11"));

        PricingQuote quote = PricingCalculator.calculate(rule, new BigDecimal("4.33"), new BigDecimal("5.33"), DAYTIME);

        // 1.33 × 1.33 = 1.7689 → 1.77；0.33 × 1.11 = 0.3663 → 0.37；合计 8.14
        assertEquals(new BigDecimal("1.77"), quote.getDistanceFee());
        assertEquals(new BigDecimal("0.37"), quote.getWeightFee());
        assertEquals(new BigDecimal("8.14"), quote.getTotalFee());
    }

    @Test
    @DisplayName("夜间起止时刻相同视为没有夜间时段，不收取夜间加价")
    void sameNightBoundariesMeanNoNightFee() {
        PricingRule rule = rule();
        rule.setNightStart("00:00");
        rule.setNightEnd("00:00");

        PricingQuote quote = PricingCalculator.calculate(rule, new BigDecimal("2.00"), new BigDecimal("3.00"), NIGHT);

        assertEquals(new BigDecimal("0.00"), quote.getNightFee());
        assertEquals(new BigDecimal("6.00"), quote.getTotalFee());
    }

    @Test
    @DisplayName("起步价为 0 且各项未超阈值时配送费为 0 元")
    void zeroBaseFeeCanProduceZeroTotal() {
        PricingRule rule = rule();
        rule.setBaseFee(new BigDecimal("0.00"));

        PricingQuote quote = PricingCalculator.calculate(rule, new BigDecimal("2.00"), new BigDecimal("3.00"), DAYTIME);

        assertEquals(new BigDecimal("0.00"), quote.getTotalFee());
    }

    @Test
    @DisplayName("按取送坐标计价时，距离估算与四段费用走同一入口")
    void quoteFromCoordinatesUsesSameEntry() {
        PricingCommand command = new PricingCommand();
        command.setPickupLongitude(new BigDecimal("119.300000"));
        command.setPickupLatitude(new BigDecimal("26.080000"));
        command.setDeliveryLongitude(new BigDecimal("119.300000"));
        command.setDeliveryLatitude(new BigDecimal("26.090000"));
        command.setItemWeight(new BigDecimal("3.00"));
        command.setOrderTime(DAYTIME);

        PricingQuote quote = PricingCalculator.quote(rule(), command);

        // 纬度相差 0.01° → 估算里程 1.45 公里，仍在起步里程内 → 只收起步价
        assertEquals(new BigDecimal("1.45"), quote.getDistance());
        assertEquals(new BigDecimal("6.00"), quote.getTotalFee());
    }
}
