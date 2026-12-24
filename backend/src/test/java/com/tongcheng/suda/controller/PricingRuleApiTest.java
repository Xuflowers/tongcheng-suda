package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 计价规则接口的 HTTP seam 测试：只断言响应体与可观察行为，不触碰私有实现。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(statements = "UPDATE pricing_rule SET base_fee = 6.00, base_distance = 3.00, per_km_fee = 2.00, "
        + "free_weight = 5.00, per_kg_fee = 1.00, night_start = '22:00', night_end = '06:00', "
        + "night_fee = 3.00 WHERE id = 1")
class PricingRuleApiTest {

    private static final String ADMIN_ID = "1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    /** 登录态由 JWT 拦截器校验，这里按管理员角色签发测试令牌 */
    private String bearer(String userId) {
        return "Bearer " + jwtUtil.generate(Long.valueOf(userId), "ADMIN");
    }

    @Test
    @DisplayName("平台管理员可以读到建表脚本预置的计价规则")
    void adminCanReadPricingRule() throws Exception {
        mockMvc.perform(get("/admin/pricing").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.baseFee").value(6.00))
                .andExpect(jsonPath("$.data.baseDistance").value(3.00))
                .andExpect(jsonPath("$.data.perKmFee").value(2.00))
                .andExpect(jsonPath("$.data.freeWeight").value(5.00))
                .andExpect(jsonPath("$.data.perKgFee").value(1.00))
                .andExpect(jsonPath("$.data.nightStart").value("22:00"))
                .andExpect(jsonPath("$.data.nightEnd").value("06:00"))
                .andExpect(jsonPath("$.data.nightFee").value(3.00));
    }

    @Test
    @DisplayName("平台管理员保存新计价参数后，再读取到的是新值")
    void adminCanUpdatePricingRule() throws Exception {
        String body = """
                {
                  "baseFee": 8.50,
                  "baseDistance": 4.00,
                  "perKmFee": 2.50,
                  "freeWeight": 6.00,
                  "perKgFee": 1.50,
                  "nightStart": "23:00",
                  "nightEnd": "05:30",
                  "nightFee": 4.00
                }
                """;

        mockMvc.perform(put("/admin/pricing").header("Authorization", bearer(ADMIN_ID))
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.baseFee").value(8.50))
                .andExpect(jsonPath("$.data.nightStart").value("23:00"))
                .andExpect(jsonPath("$.data.nightEnd").value("05:30"));

        mockMvc.perform(get("/admin/pricing").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.baseFee").value(8.50))
                .andExpect(jsonPath("$.data.baseDistance").value(4.00))
                .andExpect(jsonPath("$.data.perKmFee").value(2.50))
                .andExpect(jsonPath("$.data.freeWeight").value(6.00))
                .andExpect(jsonPath("$.data.perKgFee").value(1.50))
                .andExpect(jsonPath("$.data.nightFee").value(4.00));
    }

    @Test
    @DisplayName("未登录不能读取或修改计价规则")
    void anonymousCannotTouchPricingRule() throws Exception {
        mockMvc.perform(get("/admin/pricing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));

        mockMvc.perform(put("/admin/pricing").contentType(APPLICATION_JSON)
                        .content("{\"baseFee\":8.5,\"baseDistance\":4,\"perKmFee\":2.5,\"freeWeight\":6,"
                                + "\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}"))
                .andExpect(jsonPath("$.code").value(401));
    }

    @ParameterizedTest(name = "非法计价参数被拒绝：{0}")
    @ValueSource(strings = {
            "{\"baseFee\":-1,\"baseDistance\":4,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}",
            "{\"baseFee\":8.5,\"baseDistance\":0,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}",
            "{\"baseFee\":8.5,\"baseDistance\":1000,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}",
            "{\"baseFee\":8.5,\"baseDistance\":4,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"25:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}",
            "{\"baseFee\":8.5,\"baseDistance\":4,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"5:30\",\"nightFee\":4}",
            "{\"baseFee\":null,\"baseDistance\":4,\"perKmFee\":2.5,\"freeWeight\":6,\"perKgFee\":1.5,\"nightStart\":\"23:00\",\"nightEnd\":\"05:30\",\"nightFee\":4}"
    })
    @DisplayName("平台管理员提交非法计价参数时被拒绝，且原有规则不变")
    void invalidPricingRuleIsRejected(String body) throws Exception {
        mockMvc.perform(put("/admin/pricing").header("Authorization", bearer(ADMIN_ID))
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/admin/pricing").header("Authorization", bearer(ADMIN_ID)))
                .andExpect(jsonPath("$.data.baseFee").value(6.00))
                .andExpect(jsonPath("$.data.baseDistance").value(3.00));
    }
}
