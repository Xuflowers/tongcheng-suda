package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.PricingRule;
import org.apache.ibatis.annotations.Param;

/**
 * 计价规则持久层接口，SQL 全部写在 PricingRuleMapper.xml 中（见 ADR 0001）。
 */
public interface PricingRuleMapper {

    PricingRule selectById(@Param("id") Long id);

    int updateById(PricingRule rule);
}
