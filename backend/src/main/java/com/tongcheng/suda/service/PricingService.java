package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.dto.PricingCommand;
import com.tongcheng.suda.dto.PricingQuote;
import com.tongcheng.suda.entity.PricingRule;
import com.tongcheng.suda.mapper.PricingRuleMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 计价规则维护与计价入口：规则为单行配置，读取与更新都针对固定主键。
 */
@Service
public class PricingService {

    /** 计价规则表固定只有一行，主键为 1 */
    private static final Long RULE_ID = 1L;

    private final PricingRuleMapper pricingRuleMapper;

    public PricingService(PricingRuleMapper pricingRuleMapper) {
        this.pricingRuleMapper = pricingRuleMapper;
    }

    public PricingRule getRule() {
        PricingRule rule = pricingRuleMapper.selectById(RULE_ID);
        if (rule == null) {
            throw new BusinessException("计价规则未初始化");
        }
        return rule;
    }

    public PricingRule updateRule(PricingRule rule) {
        rule.setId(RULE_ID);
        pricingRuleMapper.updateById(rule);
        return getRule();
    }

    /**
     * 按当前规则为一次配送计价，供寄件人侧试算与创建订单调用。
     */
    public PricingQuote quote(PricingCommand command) {
        BigDecimal distance = DistanceCalculator.calculate(
                command.getPickupLongitude(), command.getPickupLatitude(),
                command.getDeliveryLongitude(), command.getDeliveryLatitude());
        return PricingCalculator.calculate(getRule(), distance, command.getItemWeight(), command.getOrderTime());
    }
}
