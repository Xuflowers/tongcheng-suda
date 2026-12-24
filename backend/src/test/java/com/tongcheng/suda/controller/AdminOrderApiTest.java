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
 * 管理端订单监控的 HTTP seam 测试：多条件分页筛选与完整订单详情。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/admin-order-seed.sql")
class AdminOrderApiTest {

    private static final String ADMIN_ID = "9501";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    /** 登录态由 JWT 拦截器校验，这里按管理员角色签发测试令牌 */
    private String bearer(String userId) {
        return "Bearer " + jwtUtil.generate(Long.valueOf(userId), "ADMIN");
    }

    @Test
    @DisplayName("订单列表默认按下单时间倒序分页，并带寄件人手机号与骑手姓名")
    void listOrdersWithSenderPhoneAndRiderName() throws Exception {
        mockMvc.perform(get("/admin/orders").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(6))
                .andExpect(jsonPath("$.data.list.length()").value(6))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9406"))
                .andExpect(jsonPath("$.data.list[3].orderNo").value("TC9402"))
                .andExpect(jsonPath("$.data.list[3].senderPhone").value("13900009501"))
                .andExpect(jsonPath("$.data.list[3].riderName").value("骑手甲"));
    }

    @Test
    @DisplayName("订单列表按状态筛选")
    void filterOrdersByStatus() throws Exception {
        mockMvc.perform(get("/admin/orders").param("status", "SIGNED").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9402"))
                .andExpect(jsonPath("$.data.list[0].payStatus").value("PAID"));
    }

    @Test
    @DisplayName("订单列表按寄件人手机号筛选")
    void filterOrdersBySenderPhone() throws Exception {
        mockMvc.perform(get("/admin/orders").param("senderPhone", "13900009501")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.total").value(6));

        mockMvc.perform(get("/admin/orders").param("senderPhone", "13900000000")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.list.length()").value(0));
    }

    @Test
    @DisplayName("订单列表按骑手筛选")
    void filterOrdersByRider() throws Exception {
        mockMvc.perform(get("/admin/orders").param("riderId", "9503").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9403"));
    }

    @Test
    @DisplayName("订单列表按下单日期区间筛选，起止日期均包含当天")
    void filterOrdersByCreateDateRange() throws Exception {
        mockMvc.perform(get("/admin/orders")
                        .param("startDate", "2026-12-21").param("endDate", "2026-12-21")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9402"))
                .andExpect(jsonPath("$.data.list[1].orderNo").value("TC9404"));
    }

    @Test
    @DisplayName("订单列表支持分页")
    void listOrdersWithPagination() throws Exception {
        mockMvc.perform(get("/admin/orders").param("page", "2").param("size", "2")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(6))
                .andExpect(jsonPath("$.data.list.length()").value(2))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9403"));
    }

    @Test
    @DisplayName("开始日期晚于结束日期时返回 400")
    void invalidDateRangeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/admin/orders")
                        .param("startDate", "2026-12-22").param("endDate", "2026-12-21")
                        .header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("开始日期不能晚于结束日期"));
    }

    @Test
    @DisplayName("订单详情返回计价明细、各节点时间、寄件人手机号与骑手姓名")
    void orderDetailContainsPricingAndTimes() throws Exception {
        mockMvc.perform(get("/admin/orders/9402").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value("TC9402"))
                .andExpect(jsonPath("$.data.senderPhone").value("13900009501"))
                .andExpect(jsonPath("$.data.riderId").value(9502))
                .andExpect(jsonPath("$.data.riderName").value("骑手甲"))
                .andExpect(jsonPath("$.data.itemType").value("生鲜"))
                .andExpect(jsonPath("$.data.itemWeight").value(7.00))
                .andExpect(jsonPath("$.data.baseFee").value(6.00))
                .andExpect(jsonPath("$.data.distanceFee").value(3.50))
                .andExpect(jsonPath("$.data.weightFee").value(1.00))
                .andExpect(jsonPath("$.data.nightFee").value(2.00))
                .andExpect(jsonPath("$.data.totalFee").value(12.50))
                .andExpect(jsonPath("$.data.payStatus").value("PAID"))
                .andExpect(jsonPath("$.data.createTime").value("2026-12-21T23:30:00"))
                .andExpect(jsonPath("$.data.acceptTime").value("2026-12-21T23:32:00"))
                .andExpect(jsonPath("$.data.pickupTime").value("2026-12-21T23:50:00"))
                .andExpect(jsonPath("$.data.signTime").value("2026-12-22T00:10:00"))
                .andExpect(jsonPath("$.data.signCode").doesNotExist());
    }

    @Test
    @DisplayName("骑手 ID 填了非数字时按参数错误返回 400，而不是系统异常")
    void invalidRiderIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/admin/orders").param("riderId", "abc").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数格式不正确：riderId"));
    }

    @Test
    @DisplayName("订单详情不存在时返回 404")
    void missingOrderDetailReturnsNotFound() throws Exception {
        mockMvc.perform(get("/admin/orders/999999").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("订单不存在"));
    }

    @Test
    @DisplayName("未登录不能查询订单监控")
    void anonymousCannotListOrders() throws Exception {
        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }
}
