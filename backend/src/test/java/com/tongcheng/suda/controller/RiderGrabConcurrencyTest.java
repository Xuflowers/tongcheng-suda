package com.tongcheng.suda.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.tongcheng.suda.common.JwtUtil;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 并发抢单验证：同一订单只有一个骑手抢到，另一个得到 409（见 ADR 0003）。
 * 该用例不使用回滚事务，种子数据在 @Sql 中独立提交，结束后由下次执行前的 DELETE 清理。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/sql/rider-grab-seed.sql")
class RiderGrabConcurrencyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("两名骑手同时抢同一订单时只有一人成功")
    void onlyOneRiderWinsConcurrentGrab() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> first = executor.submit(grabTask("9001", start));
            Future<Integer> second = executor.submit(grabTask("9005", start));
            start.countDown();

            List<Integer> codes = Stream.of(first, second).map(this::codeOf).sorted().toList();
            assertEquals(List.of(200, 409), codes);
        } finally {
            executor.shutdownNow();
        }

        String riderStatus = jdbcTemplate.queryForObject(
                "SELECT CONCAT(status, ':', rider_id) FROM delivery_order WHERE id = 9101", String.class);
        assertTrue(Arrays.asList("ACCEPTED:9001", "ACCEPTED:9005").contains(riderStatus), riderStatus);
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM rider_profile WHERE user_id IN (9001, 9005) AND accept_count = 1", Integer.class));
    }

    private Callable<Integer> grabTask(String riderId, CountDownLatch latch) {
        return () -> {
            latch.await();
            MvcResult result = mockMvc.perform(post("/rider/orders/9101/accept")
                    .header("Authorization", "Bearer " + jwtUtil.generate(Long.valueOf(riderId), "RIDER")))
                    .andReturn();
            return JsonPath.read(result.getResponse().getContentAsString(), "$.code");
        };
    }

    private Integer codeOf(Future<Integer> future) {
        try {
            return future.get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
