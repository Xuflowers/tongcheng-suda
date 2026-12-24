package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.dto.IncomeSummary;
import com.tongcheng.suda.dto.RiderProfileView;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 骑手工作台：收入、资料与接单开关。收入只统计已签收订单。
 */
@Service
public class RiderProfileService {

    private static final String AUDIT_APPROVED = "APPROVED";

    private final RiderProfileMapper riderProfileMapper;
    private final DeliveryOrderMapper deliveryOrderMapper;

    public RiderProfileService(RiderProfileMapper riderProfileMapper,
                               DeliveryOrderMapper deliveryOrderMapper) {
        this.riderProfileMapper = riderProfileMapper;
        this.deliveryOrderMapper = deliveryOrderMapper;
    }

    public IncomeSummary income(Long riderId) {
        RiderProfile profile = requireProfile(riderId);
        BigDecimal income = deliveryOrderMapper.sumSignedFee(riderId);

        IncomeSummary summary = new IncomeSummary();
        summary.setIncome(income == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : income);
        summary.setAcceptCount(profile.getAcceptCount());
        summary.setViolationCount(profile.getViolationCount());
        return summary;
    }

    public RiderProfileView profile(Long riderId) {
        return toView(requireProfile(riderId));
    }

    @Transactional(rollbackFor = Exception.class)
    public RiderProfileView switchAccept(Long riderId, Integer enabled) {
        RiderProfile profile = requireProfile(riderId);
        if (Integer.valueOf(1).equals(enabled) && !AUDIT_APPROVED.equals(profile.getAuditStatus())) {
            throw new BusinessException(403, "骑手资质未通过审核，不能开启接单");
        }
        riderProfileMapper.updateAcceptEnabled(riderId, enabled);
        return profile(riderId);
    }

    private RiderProfile requireProfile(Long riderId) {
        RiderProfile profile = riderProfileMapper.selectByUserId(riderId);
        if (profile == null) {
            throw new BusinessException(403, "当前账号不是骑手账号");
        }
        return profile;
    }

    private RiderProfileView toView(RiderProfile profile) {
        RiderProfileView view = new RiderProfileView();
        view.setRealName(profile.getRealName());
        view.setHealthCertNo(profile.getHealthCertNo());
        view.setAuditStatus(profile.getAuditStatus());
        view.setAuditRemark(profile.getAuditRemark());
        view.setAcceptEnabled(profile.getAcceptEnabled());
        return view;
    }
}
