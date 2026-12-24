package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 统计看板的 HTTP seam 测试：当日订单量、完成率、已签收配送费与骑手排行榜。
 * 口径：当日按下单时间归属，只统计已签收订单的收入。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/stats-seed.sql")
class StatsApiTest {

    private static final String ADMIN_ID = "9601";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    /** 登录态由 JWT 拦截器校验，这里按管理员角色签发测试令牌 */
    private String bearer(String userId) {
        return "Bearer " + jwtUtil.generate(Long.valueOf(userId), "ADMIN");
    }

    @Test
    @DisplayName("统计总览返回当日订单量、完成率与已签收配送费合计")
    void overviewReturnsDailyMetrics() throws Exception {
        mockMvc.perform(get("/admin/stats/overview").param("date", "2026-12-21")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.date").value("2026-12-21"))
                .andExpect(jsonPath("$.data.orderCount").value(8))
                .andExpect(jsonPath("$.data.signedCount").value(4))
                .andExpect(jsonPath("$.data.completionRate").value(0.5))
                .andExpect(jsonPath("$.data.signedFeeTotal").value(34.00));
    }

    @Test
    @DisplayName("骑手排行榜按当日已签收单量降序，并附各自配送费合计")
    void rankingSortsRidersBySignedOrderCount() throws Exception {
        mockMvc.perform(get("/admin/stats/overview").param("date", "2026-12-21")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.riderRanking.length()").value(3))
                .andExpect(jsonPath("$.data.riderRanking[0].riderId").value(9602))
                .andExpect(jsonPath("$.data.riderRanking[0].riderName").value("骑手甲"))
                .andExpect(jsonPath("$.data.riderRanking[0].orderCount").value(2))
                .andExpect(jsonPath("$.data.riderRanking[0].feeTotal").value(16.00))
                .andExpect(jsonPath("$.data.riderRanking[1].riderName").value("骑手乙"))
                .andExpect(jsonPath("$.data.riderRanking[1].feeTotal").value(12.00))
                .andExpect(jsonPath("$.data.riderRanking[2].riderName").value("骑手丙"));
    }

    @Test
    @DisplayName("订单按下单时间归属当日，次日签收的订单不计入前一日")
    void ordersBelongToTheirCreateDate() throws Exception {
        mockMvc.perform(get("/admin/stats/overview").param("date", "2026-12-22")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.orderCount").value(1))
                .andExpect(jsonPath("$.data.signedCount").value(1))
                .andExpect(jsonPath("$.data.completionRate").value(1.0))
                .andExpect(jsonPath("$.data.signedFeeTotal").value(8.00))
                .andExpect(jsonPath("$.data.riderRanking.length()").value(1));
    }

    @Test
    @DisplayName("当日没有订单时完成率与金额均为 0，排行榜为空")
    void emptyDayReturnsZeroMetrics() throws Exception {
        mockMvc.perform(get("/admin/stats/overview").param("date", "2026-12-25")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderCount").value(0))
                .andExpect(jsonPath("$.data.signedCount").value(0))
                .andExpect(jsonPath("$.data.completionRate").value(0.0))
                .andExpect(jsonPath("$.data.signedFeeTotal").value(0.00))
                .andExpect(jsonPath("$.data.riderRanking.length()").value(0));
    }

    @Test
    @DisplayName("不传日期时默认统计当天")
    void defaultsToToday() throws Exception {
        mockMvc.perform(get("/admin/stats/overview").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.date").exists());
    }

    @Test
    @DisplayName("未登录不能查看统计看板")
    void anonymousCannotSeeOverview() throws Exception {
        mockMvc.perform(get("/admin/stats/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }
}
