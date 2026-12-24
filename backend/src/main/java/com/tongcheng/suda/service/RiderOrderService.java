package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.dto.OrderSummary;
import com.tongcheng.suda.dto.PageResult;
import com.tongcheng.suda.entity.DeliveryOrder;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 骑手侧订单：抢单大厅与抢单。订单状态流转一律走带前置状态条件的更新（见 ADR 0003）。
 */
@Service
public class RiderOrderService {

    private static final String AUDIT_APPROVED = "APPROVED";
    private static final int PAGE_SIZE_LIMIT = 100;

    private final DeliveryOrderMapper deliveryOrderMapper;
    private final RiderProfileMapper riderProfileMapper;

    public RiderOrderService(DeliveryOrderMapper deliveryOrderMapper, RiderProfileMapper riderProfileMapper) {
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.riderProfileMapper = riderProfileMapper;
    }

    public PageResult<OrderSummary> pool(Long riderId, int page, int size, String sort) {
        requireActiveRider(riderId);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), PAGE_SIZE_LIMIT);
        long total = deliveryOrderMapper.countPool();
        List<OrderSummary> list = total == 0
                ? List.of()
                : deliveryOrderMapper.selectPool((safePage - 1) * safeSize, safeSize,
                        "distance".equals(sort) ? "distance" : "createTime")
                .stream()
                .map(this::toSummary)
                .toList();
        return PageResult.of(total, list);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary accept(Long orderId, Long riderId) {
        requireActiveRider(riderId);

        DeliveryOrder order = deliveryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!"PAID".equals(order.getPayStatus())) {
            throw new BusinessException(400, "订单当前不可抢");
        }
        if (!"WAITING_ACCEPT".equals(order.getStatus())) {
            throw new BusinessException(409, "手慢了，订单已被接走");
        }

        int affected = deliveryOrderMapper.acceptById(orderId, riderId, LocalDateTime.now());
        if (affected == 0) {
            throw new BusinessException(409, "手慢了，订单已被接走");
        }
        riderProfileMapper.incrementAcceptCount(riderId);
        return toSummary(deliveryOrderMapper.selectById(orderId));
    }

    /** 只有审核通过且接单开关开启的骑手才能查看抢单池与抢单（见 ADR 0004） */
    private void requireActiveRider(Long riderId) {
        RiderProfile profile = riderProfileMapper.selectByUserId(riderId);
        if (profile == null || !AUDIT_APPROVED.equals(profile.getAuditStatus())) {
            throw new BusinessException(403, "骑手资质未通过审核，暂时不能抢单");
        }
        if (!Integer.valueOf(1).equals(profile.getAcceptEnabled())) {
            throw new BusinessException(403, "接单开关未开启，请先在个人中心开启");
        }
    }

    private OrderSummary toSummary(DeliveryOrder order) {
        OrderSummary summary = new OrderSummary();
        summary.setId(order.getId());
        summary.setOrderNo(order.getOrderNo());
        summary.setPickupAddress(order.getPickupAddress());
        summary.setDeliveryAddress(order.getDeliveryAddress());
        summary.setItemType(order.getItemType());
        summary.setItemWeight(order.getItemWeight());
        summary.setDistance(order.getDistance());
        summary.setTotalFee(order.getTotalFee());
        summary.setStatus(order.getStatus());
        summary.setRiderId(order.getRiderId());
        summary.setCreateTime(order.getCreateTime());
        return summary;
    }
}
