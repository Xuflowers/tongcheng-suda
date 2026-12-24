package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.PricingCommand;
import com.tongcheng.suda.dto.PricingQuote;
import com.tongcheng.suda.dto.PricingResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计价契约（SPEC F10）的实现：把下单侧的坐标与重量交给四段计价引擎，返回统一 PricingResult。
 */
@Service
public class PricingServiceImpl implements PricingService {

    private final PricingRuleService pricingRuleService;

    public PricingServiceImpl(PricingRuleService pricingRuleService) {
        this.pricingRuleService = pricingRuleService;
    }

    @Override
    public PricingResult calculate(BigDecimal pickupLng, BigDecimal pickupLat,
                                   BigDecimal deliveryLng, BigDecimal deliveryLat,
                                   BigDecimal weightKg, LocalDateTime orderTime) {
        PricingCommand command = new PricingCommand();
        command.setPickupLongitude(pickupLng);
        command.setPickupLatitude(pickupLat);
        command.setDeliveryLongitude(deliveryLng);
        command.setDeliveryLatitude(deliveryLat);
        command.setItemWeight(weightKg);
        command.setOrderTime(orderTime);

        PricingQuote quote = pricingRuleService.quote(command);
        return PricingResult.builder()
                .distance(quote.getDistance())
                .baseFee(quote.getBaseFee())
                .distanceFee(quote.getDistanceFee())
                .weightFee(quote.getWeightFee())
                .nightFee(quote.getNightFee())
                .totalFee(quote.getTotalFee())
                .build();
    }
}
