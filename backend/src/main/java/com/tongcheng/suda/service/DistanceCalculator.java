package com.tongcheng.suda.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 距离估算：取件与送达两端的 Haversine 直线距离，乘以道路系数 1.3（见 ADR 0005）。
 */
public final class DistanceCalculator {

    /** 地球平均半径（公里） */
    private static final double EARTH_RADIUS_KM = 6371.0;

    /** 道路系数：直线距离折算为实际道路里程 */
    private static final BigDecimal ROAD_FACTOR = new BigDecimal("1.3");

    /** 里程保留两位小数 */
    private static final int SCALE = 2;

    private DistanceCalculator() {
    }

    public static BigDecimal calculate(BigDecimal pickupLongitude, BigDecimal pickupLatitude,
                                       BigDecimal deliveryLongitude, BigDecimal deliveryLatitude) {
        double lat1 = Math.toRadians(pickupLatitude.doubleValue());
        double lat2 = Math.toRadians(deliveryLatitude.doubleValue());
        double deltaLat = lat2 - lat1;
        double deltaLng = Math.toRadians(deliveryLongitude.doubleValue()) - Math.toRadians(pickupLongitude.doubleValue());

        double a = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(deltaLng / 2), 2);
        double centralAngle = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return BigDecimal.valueOf(EARTH_RADIUS_KM * centralAngle)
                .multiply(ROAD_FACTOR)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }
}
