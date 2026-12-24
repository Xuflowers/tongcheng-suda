package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.entity.PricingRule;
import com.tongcheng.suda.mapper.PricingRuleMapper;
import org.springframework.stereotype.Service;

/**
 * 计价规则维护：规则为单行配置，读取与更新都针对固定主键。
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
}
