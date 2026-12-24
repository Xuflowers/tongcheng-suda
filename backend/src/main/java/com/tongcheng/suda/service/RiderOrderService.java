package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.dto.OrderSummary;
import com.tongcheng.suda.dto.RiderOrderDetail;
import com.tongcheng.suda.entity.DeliveryOrder;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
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
    private final Clock clock;

    public RiderOrderService(DeliveryOrderMapper deliveryOrderMapper, RiderProfileMapper riderProfileMapper,
                             Clock clock) {
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.riderProfileMapper = riderProfileMapper;
        this.clock = clock;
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

        int affected = deliveryOrderMapper.acceptById(orderId, riderId, LocalDateTime.now(clock));
        if (affected == 0) {
            throw new BusinessException(409, "手慢了，订单已被接走");
        }
        riderProfileMapper.incrementAcceptCount(riderId);
        return toSummary(deliveryOrderMapper.selectById(orderId));
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary abandon(Long orderId, Long riderId) {
        requireOwnedOrder(orderId, riderId, "ACCEPTED", "订单当前不可放弃接单");
        int affected = deliveryOrderMapper.abandonById(orderId, riderId);
        if (affected == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        riderProfileMapper.incrementViolationCount(riderId);
        return toSummary(deliveryOrderMapper.selectById(orderId));
    }

    /** 我的订单：默认返回已接单与配送中的订单，可按单个状态筛选 */
    public PageResult<OrderSummary> myOrders(Long riderId, String status, int page, int size) {
        String normalized = normalizeStatus(status);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), PAGE_SIZE_LIMIT);
        long total = deliveryOrderMapper.countByRider(riderId, normalized);
        List<OrderSummary> list = total == 0
                ? List.of()
                : deliveryOrderMapper.selectByRider(riderId, normalized,
                        (safePage - 1) * safeSize, safeSize).stream()
                .map(this::toSummary)
                .toList();
        return PageResult.of(total, list);
    }

    /** 订单详情：只有本单骑手可查看，含计价明细与节点时间 */
    public RiderOrderDetail detail(Long orderId, Long riderId) {
        RiderOrderDetail detail = deliveryOrderMapper.selectRiderOrderDetail(orderId);
        if (detail == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (detail.getRiderId() == null || !riderId.equals(detail.getRiderId())) {
            throw new BusinessException(403, "这不是你的订单");
        }
        return detail;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary pickUp(Long orderId, Long riderId) {
        requireOwnedOrder(orderId, riderId, "ACCEPTED", "订单当前不可取件");
        int affected = deliveryOrderMapper.pickupById(orderId, riderId, LocalDateTime.now(clock));
        if (affected == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        return toSummary(deliveryOrderMapper.selectById(orderId));
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary sign(Long orderId, Long riderId, String signCode) {
        DeliveryOrder order = requireOwnedOrder(orderId, riderId, "DELIVERING", "订单当前不可签收");
        if (!order.getSignCode().equals(signCode)) {
            throw new BusinessException(400, "签收码不正确");
        }
        int affected = deliveryOrderMapper.signById(orderId, riderId, signCode, LocalDateTime.now(clock));
        if (affected == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        return toSummary(deliveryOrderMapper.selectById(orderId));
    }

    /** 只接受已知订单状态；空值或未知取值按"进行中"（已接单 + 配送中）处理 */
    private String normalizeStatus(String status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case "ACCEPTED", "DELIVERING", "SIGNED", "CANCELLED", "CLOSED" -> status;
            default -> null;
        };
    }

    private DeliveryOrder requireOwnedOrder(Long orderId, Long riderId, String expectedStatus,
                                            String stateMessage) {
        DeliveryOrder order = deliveryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getRiderId() != null && !riderId.equals(order.getRiderId())) {
            throw new BusinessException(403, "这不是你的订单");
        }
        if (!expectedStatus.equals(order.getStatus())) {
            throw new BusinessException(400, stateMessage);
        }
        return order;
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
