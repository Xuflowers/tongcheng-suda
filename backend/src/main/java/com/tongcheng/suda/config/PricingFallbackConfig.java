package com.tongcheng.suda.config;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.dto.PricingResult;
import com.tongcheng.suda.service.PricingService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计价服务占位实现。
 *
 * <p>#12（F10）合并前，容器里没有 PricingService 实现，本占位保证应用可正常启动，
 * 调用时明确返回"服务未就绪"，避免用假价格污染订单数据。
 * #12 的 @Service 实现注册后，本 Bean 自动失效（@ConditionalOnMissingBean）。
 */
@Configuration
public class PricingFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(PricingService.class)
    public PricingService pricingServicePlaceholder() {
        return new PricingService() {
            @Override
            public PricingResult calculate(BigDecimal pickupLng, BigDecimal pickupLat,
                                           BigDecimal deliveryLng, BigDecimal deliveryLat,
                                           BigDecimal weightKg, LocalDateTime orderTime) {
                throw new BusinessException(503, "计价服务尚未实现（跟踪 issue #12），暂不能下单或试算");
            }
        };
    }
}
