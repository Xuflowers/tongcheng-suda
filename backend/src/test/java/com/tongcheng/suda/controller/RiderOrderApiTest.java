package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 骑手抢单的 HTTP seam 测试：抢单大厅只展示已支付待接单订单。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "/sql/rider-grab-seed.sql")
class RiderOrderApiTest {

    private static final String RIDER_ID = "9001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    /** 登录态由 JWT 拦截器校验，这里按骑手角色签发测试令牌 */
    private String bearer(String userId) {
        return "Bearer " + jwtUtil.generate(Long.valueOf(userId), "RIDER");
    }

    @Test
    @DisplayName("抢单大厅只显示已支付的待接单订单")
    void poolOnlyShowsPaidWaitingOrders() throws Exception {
        mockMvc.perform(get("/rider/orders/pool").header("Authorization", bearer(RIDER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9101"))
                .andExpect(jsonPath("$.data.list[0].totalFee").value(6.00))
                .andExpect(jsonPath("$.data.list[0].distance").value(1.45))
                .andExpect(jsonPath("$.data.list[0].signCode").doesNotExist())
                .andExpect(jsonPath("$.data.list[0].pickupContactPhone").doesNotExist());
    }

    @Test
    @DisplayName("审核通过且开关开启的骑手抢单成功，订单从大厅消失且接单数加一")
    void approvedRiderCanGrabOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer(RIDER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.data.riderId").value(9001));

        mockMvc.perform(get("/rider/orders/pool").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.data.total").value(0));

        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT accept_count FROM rider_profile WHERE user_id = 9001", Integer.class));
    }

    @Test
    @DisplayName("同一订单被抢走后，后到的骑手得到 409 与可读提示")
    void grabbingTakenOrderReturnsConflict() throws Exception {
        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer(RIDER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("手慢了，订单已被接走"));
    }

    @Test
    @DisplayName("待审核骑手抢单被拒绝")
    void pendingRiderCannotGrabOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer("9002")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("接单开关关闭的骑手抢单被拒绝")
    void riderWithAcceptSwitchOffCannotGrabOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer("9004")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("未支付订单不可被抢，返回不可抢提示")
    void unpaidOrderCannotBeGrabbed() throws Exception {
        mockMvc.perform(post("/rider/orders/9102/accept").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("订单当前不可抢"));
    }

    @Test
    @DisplayName("待审核骑手看不到抢单大厅")
    void pendingRiderCannotSeePool() throws Exception {
        mockMvc.perform(get("/rider/orders/pool").header("Authorization", bearer("9002")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("骑手确认取件后订单进入配送中并记录取件时间")
    void riderCanPickUpAcceptedOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9103/pickup").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("DELIVERING"));

        assertEquals("DELIVERING", jdbcTemplate.queryForObject(
                "SELECT status FROM delivery_order WHERE id = 9103", String.class));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery_order WHERE id = 9103 AND pickup_time IS NOT NULL", Integer.class));
    }

    @Test
    @DisplayName("非本单骑手不能取件")
    void otherRiderCannotPickUp() throws Exception {
        mockMvc.perform(post("/rider/orders/9103/pickup").header("Authorization", bearer("9005")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("待接单订单不能取件")
    void waitingOrderCannotBePickedUp() throws Exception {
        mockMvc.perform(post("/rider/orders/9101/pickup").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("签收码正确时订单签收完成")
    void riderSignsWithCorrectCode() throws Exception {
        mockMvc.perform(post("/rider/orders/9104/sign").header("Authorization", bearer(RIDER_ID))
                        .contentType("application/json").content("{\"signCode\":\"4567\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("SIGNED"));

        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery_order WHERE id = 9104 AND sign_time IS NOT NULL", Integer.class));
    }

    @Test
    @DisplayName("签收码错误时订单状态不变")
    void wrongSignCodeKeepsOrderDelivering() throws Exception {
        mockMvc.perform(post("/rider/orders/9104/sign").header("Authorization", bearer(RIDER_ID))
                        .contentType("application/json").content("{\"signCode\":\"0000\"}"))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("签收码不正确"));

        assertEquals("DELIVERING", jdbcTemplate.queryForObject(
                "SELECT status FROM delivery_order WHERE id = 9104", String.class));
    }

    @Test
    @DisplayName("非本单骑手不能签收")
    void otherRiderCannotSign() throws Exception {
        mockMvc.perform(post("/rider/orders/9104/sign").header("Authorization", bearer("9005"))
                        .contentType("application/json").content("{\"signCode\":\"4567\"}"))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("我的订单默认分页返回已接单与配送中的订单，且不含签收码")
    void riderSeesOwnActiveOrders() throws Exception {
        mockMvc.perform(get("/rider/orders").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list.length()").value(2))
                .andExpect(jsonPath("$.data.list[0].signCode").doesNotExist());
    }

    @Test
    @DisplayName("我的订单可按状态筛选历史订单")
    void riderCanFilterOrdersByStatus() throws Exception {
        mockMvc.perform(get("/rider/orders").param("status", "SIGNED").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("TC9105"));
    }

    @Test
    @DisplayName("签收码不是 4 位数字时被拒绝")
    void nonFourDigitSignCodeIsRejected() throws Exception {
        mockMvc.perform(post("/rider/orders/9104/sign").header("Authorization", bearer(RIDER_ID))
                        .contentType("application/json").content("{\"signCode\":\"12345\"}"))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("已接单未取件时放弃接单，订单回到抢单池并累计违约次数")
    void riderCanAbandonAcceptedOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9103/abandon").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("WAITING_ACCEPT"));

        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery_order WHERE id = 9103 AND rider_id IS NULL AND accept_time IS NULL",
                Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT violation_count FROM rider_profile WHERE user_id = 9001", Integer.class));

        mockMvc.perform(get("/rider/orders/pool").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.data.total").value(2));
    }

    @Test
    @DisplayName("配送中的订单不能放弃接单")
    void deliveringOrderCannotBeAbandoned() throws Exception {
        mockMvc.perform(post("/rider/orders/9104/abandon").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("非本单骑手不能放弃接单")
    void otherRiderCannotAbandonOrder() throws Exception {
        mockMvc.perform(post("/rider/orders/9103/abandon").header("Authorization", bearer("9005")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("我的收入只统计已签收订单")
    void incomeCountsOnlySignedOrders() throws Exception {
        mockMvc.perform(get("/rider/income").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.income").value(10.00))
                .andExpect(jsonPath("$.data.acceptCount").value(0))
                .andExpect(jsonPath("$.data.violationCount").value(0));
    }

    @Test
    @DisplayName("骑手资料返回审核状态且不暴露身份证号")
    void riderProfileHidesIdCard() throws Exception {
        mockMvc.perform(get("/rider/profile").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.auditStatus").value("APPROVED"))
                .andExpect(jsonPath("$.data.acceptEnabled").value(1))
                .andExpect(jsonPath("$.data.idCard").doesNotExist());
    }

    @Test
    @DisplayName("关闭接单开关后不能继续抢单")
    void switchingOffAcceptPreventsGrabbing() throws Exception {
        mockMvc.perform(put("/rider/accept-switch").header("Authorization", bearer(RIDER_ID))
                        .contentType("application/json").content("{\"enabled\":0}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.acceptEnabled").value(0));

        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("接单开关与审核状态互不影响：待审核骑手也能开启开关，但仍不能抢单")
    void pendingRiderCanSwitchAcceptButCannotGrab() throws Exception {
        mockMvc.perform(put("/rider/accept-switch").header("Authorization", bearer("9002"))
                        .contentType("application/json").content("{\"enabled\":1}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.acceptEnabled").value(1));

        mockMvc.perform(post("/rider/orders/9101/accept").header("Authorization", bearer("9002")))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("接单开关与审核状态互不影响：待审核骑手也可以关闭开关")
    void pendingRiderCanSwitchAcceptOff() throws Exception {
        mockMvc.perform(put("/rider/accept-switch").header("Authorization", bearer("9002"))
                        .contentType("application/json").content("{\"enabled\":0}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.acceptEnabled").value(0));
    }

    @Test
    @DisplayName("骑手可查看自己订单的完整详情，含计价明细与节点时间，但不暴露签收码")
    void riderSeesOwnOrderDetail() throws Exception {
        mockMvc.perform(get("/rider/orders/9105").header("Authorization", bearer(RIDER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value("TC9105"))
                .andExpect(jsonPath("$.data.status").value("SIGNED"))
                .andExpect(jsonPath("$.data.baseFee").value(6.00))
                .andExpect(jsonPath("$.data.totalFee").value(10.00))
                .andExpect(jsonPath("$.data.deliveryContactPhone").value("13900009005"))
                .andExpect(jsonPath("$.data.signTime").exists())
                .andExpect(jsonPath("$.data.signCode").doesNotExist());
    }

    @Test
    @DisplayName("非本单骑手不能查看订单详情")
    void otherRiderCannotSeeOrderDetail() throws Exception {
        mockMvc.perform(get("/rider/orders/9105").header("Authorization", bearer("9005")))
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("这不是你的订单"));
    }

    @Test
    @DisplayName("抢单池中的无人接单订单不能被骑手当作自己的详情查看")
    void unownedPoolOrderDetailIsForbidden() throws Exception {
        mockMvc.perform(get("/rider/orders/9101").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("订单详情不存在时返回 404")
    void missingRiderOrderDetailReturnsNotFound() throws Exception {
        mockMvc.perform(get("/rider/orders/999999").header("Authorization", bearer(RIDER_ID)))
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("订单不存在"));
    }

    @Test
    @DisplayName("未登录不能查看订单详情")
    void anonymousCannotSeeOrderDetail() throws Exception {
        mockMvc.perform(get("/rider/orders/9105"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("骑手首页数字卡片统计已接单、配送中与今日已签收")
    void riderOverviewCountsWorkload() throws Exception {
        mockMvc.perform(get("/rider/overview").header("Authorization", bearer(RIDER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.toPickup").value(1))
                .andExpect(jsonPath("$.data.delivering").value(1))
                .andExpect(jsonPath("$.data.todaySigned").value(1));
    }

    @Test
    @DisplayName("待审核骑手也能查看首页卡片，数字为零")
    void pendingRiderSeesZeroOverview() throws Exception {
        mockMvc.perform(get("/rider/overview").header("Authorization", bearer("9002")))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.toPickup").value(0))
                .andExpect(jsonPath("$.data.delivering").value(0))
                .andExpect(jsonPath("$.data.todaySigned").value(0));
    }

    @Test
    @DisplayName("非骑手账号不能查看骑手首页卡片")
    void senderCannotSeeRiderOverview() throws Exception {
        mockMvc.perform(get("/rider/overview").header("Authorization", bearer("9003")))
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("当前账号不是骑手账号"));
    }
}
