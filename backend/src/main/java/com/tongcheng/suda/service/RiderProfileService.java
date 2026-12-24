package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.dto.IncomeSummary;
import com.tongcheng.suda.dto.RiderOverview;
import com.tongcheng.suda.dto.RiderProfileView;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;

/**
 * 骑手工作台：收入、资料、接单开关与首页数字卡片。收入只统计已签收订单。
 */
@Service
public class RiderProfileService {

    private static final String AUDIT_APPROVED = "APPROVED";

    private final RiderProfileMapper riderProfileMapper;
    private final DeliveryOrderMapper deliveryOrderMapper;
    private final Clock clock;

    public RiderProfileService(RiderProfileMapper riderProfileMapper,
                               DeliveryOrderMapper deliveryOrderMapper,
                               Clock clock) {
        this.riderProfileMapper = riderProfileMapper;
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.clock = clock;
    }

    public RiderOverview overview(Long riderId) {
        requireProfile(riderId);
        LocalDate today = LocalDate.now(clock);

        RiderOverview overview = new RiderOverview();
        overview.setToPickup(deliveryOrderMapper.countByRider(riderId, "ACCEPTED"));
        overview.setDelivering(deliveryOrderMapper.countByRider(riderId, "DELIVERING"));
        overview.setTodaySigned(deliveryOrderMapper.countSignedBetween(riderId,
                today.atStartOfDay(), today.plusDays(1).atStartOfDay()));
        return overview;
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
