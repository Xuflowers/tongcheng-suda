package com.tongcheng.suda.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 距离估算纯函数测试：直线距离 × 道路系数 1.3，保留两位小数（见 ADR 0005）。
 */
class DistanceCalculatorTest {

    @Test
    @DisplayName("同一坐标的估算里程为 0")
    void samePointHasZeroDistance() {
        BigDecimal distance = DistanceCalculator.calculate(
                new BigDecimal("119.300000"), new BigDecimal("26.080000"),
                new BigDecimal("119.300000"), new BigDecimal("26.080000"));

        assertEquals(new BigDecimal("0.00"), distance);
    }

    @Test
    @DisplayName("纬度相差 0.01 度时按直线距离乘 1.3 计为 1.45 公里")
    void latitudeDifferenceIsScaledByRoadFactor() {
        // 经度相同、纬度相差 0.01° ≈ 1.1119 公里，乘道路系数 1.3 后四舍五入为 1.45
        BigDecimal distance = DistanceCalculator.calculate(
                new BigDecimal("119.300000"), new BigDecimal("26.080000"),
                new BigDecimal("119.300000"), new BigDecimal("26.090000"));

        assertEquals(new BigDecimal("1.45"), distance);
    }
}
