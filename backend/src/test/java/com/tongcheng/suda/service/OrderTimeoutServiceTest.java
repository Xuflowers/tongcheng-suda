package com.tongcheng.suda.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 超时关闭：支付后 30 分钟无人抢单的订单被自动关闭，使用可注入时钟固定"现在"。
 */
@SpringBootTest(properties = "tongcheng.timeout.enabled=false")
@Import(OrderTimeoutServiceTest.FixedClockConfig.class)
@Transactional
@Sql(scripts = "/sql/order-timeout-seed.sql")
class OrderTimeoutServiceTest {

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-25T04:00:00Z"), ZoneId.of("Asia/Shanghai"));
        }
    }

    @Autowired
    private OrderTimeoutService orderTimeoutService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("支付超过 30 分钟仍无人抢单的订单被关闭并记录应退金额")
    void expiredPaidOrderIsClosed() {
        int closed = orderTimeoutService.closeExpiredOrders();

        assertEquals(1, closed);
        assertEquals("CLOSED", statusOf(9201));
        assertEquals(0, new BigDecimal("8.00").compareTo(refundOf(9201)));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery_order WHERE id = 9201 AND finish_time = '2026-12-25 12:00:00'",
                Integer.class));
    }

    @Test
    @DisplayName("支付未满 30 分钟与已被接单的订单都不受影响")
    void freshAndAcceptedOrdersAreUntouched() {
        orderTimeoutService.closeExpiredOrders();

        assertEquals("WAITING_ACCEPT", statusOf(9202));
        assertEquals("ACCEPTED", statusOf(9203));
    }

    private String statusOf(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT status FROM delivery_order WHERE id = ?", String.class, orderId);
    }

    private BigDecimal refundOf(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT refund_amount FROM delivery_order WHERE id = ?", BigDecimal.class, orderId);
    }
}
