package com.tongcheng.suda.service.impl;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.OrderCreateDTO;
import com.tongcheng.suda.dto.OrderQueryDTO;
import com.tongcheng.suda.dto.OrderQuoteDTO;
import com.tongcheng.suda.dto.PricingResult;
import com.tongcheng.suda.entity.DeliveryOrder;
import com.tongcheng.suda.mapper.DeliveryOrderMapper;
import com.tongcheng.suda.service.OrderService;
import com.tongcheng.suda.service.PricingService;
import com.tongcheng.suda.vo.OrderCancelVO;
import com.tongcheng.suda.vo.OrderCreateVO;
import com.tongcheng.suda.vo.OrderDetailVO;
import com.tongcheng.suda.vo.OrderListVO;
import com.tongcheng.suda.vo.OrderQuoteVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 下单业务实现（骨架）。
 *
 * <p>计价逻辑由 #12（F10）实现，本类只负责调用与落库；
 * 在 #12 合并前，容器中使用 PricingFallbackConfig 的占位实现，调用会返回 503。
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String STATUS_WAITING_ACCEPT = "WAITING_ACCEPT";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String PAY_UNPAID = "UNPAID";
    private static final String PAY_PAID = "PAID";
    private static final String ROLE_ADMIN = "ADMIN";

    private final DeliveryOrderMapper deliveryOrderMapper;
    private final PricingService pricingService;

    public OrderServiceImpl(DeliveryOrderMapper deliveryOrderMapper, PricingService pricingService) {
        this.deliveryOrderMapper = deliveryOrderMapper;
        this.pricingService = pricingService;
    }

    @Override
    public OrderQuoteVO quote(OrderQuoteDTO dto) {
        PricingResult result = calculateFee(dto);
        return OrderQuoteVO.builder()
                .distance(result.getDistance())
                .baseFee(result.getBaseFee())
                .distanceFee(result.getDistanceFee())
                .weightFee(result.getWeightFee())
                .nightFee(result.getNightFee())
                .totalFee(result.getTotalFee())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCreateVO create(OrderCreateDTO dto) {
        Long senderId = UserContext.requireUserId();
        LocalDateTime now = LocalDateTime.now();

        // 计价：与试算共用同一入口，保证试算金额与落库金额一致
        PricingResult pricing = calculateFee(buildQuote(dto));

        DeliveryOrder order = new DeliveryOrder();
        order.setOrderNo(generateOrderNo());
        order.setSenderId(senderId);
        order.setPickupContactName(dto.getPickupContactName());
        order.setPickupContactPhone(dto.getPickupContactPhone());
        order.setPickupAddress(dto.getPickupAddress());
        order.setPickupLongitude(dto.getPickupLongitude());
        order.setPickupLatitude(dto.getPickupLatitude());
        order.setDeliveryContactName(dto.getDeliveryContactName());
        order.setDeliveryContactPhone(dto.getDeliveryContactPhone());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setDeliveryLongitude(dto.getDeliveryLongitude());
        order.setDeliveryLatitude(dto.getDeliveryLatitude());
        order.setItemType(dto.getItemType());
        order.setItemWeight(dto.getItemWeight());
        order.setItemRemark(dto.getItemRemark() == null ? "" : dto.getItemRemark());
        order.setItemPhoto(dto.getItemPhoto() == null ? "" : dto.getItemPhoto());
        // 价格快照：四段金额与总额同时落库，规则后续调整不影响本单（ADR 0006）
        order.setDistance(pricing.getDistance());
        order.setBaseFee(pricing.getBaseFee());
        order.setDistanceFee(pricing.getDistanceFee());
        order.setWeightFee(pricing.getWeightFee());
        order.setNightFee(pricing.getNightFee());
        order.setTotalFee(pricing.getTotalFee());
        order.setPayStatus(PAY_UNPAID);
        order.setRefundAmount(BigDecimal.ZERO);
        order.setStatus(STATUS_WAITING_ACCEPT);
        order.setSignCode(generateSignCode());
        order.setCancelReason("");
        deliveryOrderMapper.insert(order);

        return OrderCreateVO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .totalFee(order.getTotalFee())
                .signCode(order.getSignCode())
                .payStatus(order.getPayStatus())
                .status(order.getStatus())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCancelVO cancel(Long orderId, String cancelReason) {
        DeliveryOrder order = deliveryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getSenderId().equals(UserContext.requireUserId())) {
            throw new BusinessException(403, "只能取消自己的订单");
        }
        if (!STATUS_WAITING_ACCEPT.equals(order.getStatus())) {
            throw new BusinessException(409, "仅待接单状态的订单可以取消");
        }
        // 已支付的订单只记录应退金额，不发起真实退款（ADR 0005）
        BigDecimal refund = PAY_PAID.equals(order.getPayStatus()) ? order.getTotalFee() : BigDecimal.ZERO;
        String reason = StringUtils.hasText(cancelReason) ? cancelReason.trim() : "寄件人主动取消";
        int updated = deliveryOrderMapper.markCancelled(orderId, refund, reason, LocalDateTime.now());
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        return OrderCancelVO.builder()
                .orderId(orderId)
                .status(STATUS_CANCELLED)
                .refundAmount(refund)
                .build();
    }

    @Override
    public PageResult<OrderListVO> myOrders(OrderQueryDTO query) {
        Long senderId = UserContext.requireUserId();
        long total = deliveryOrderMapper.countBySender(senderId, query);
        if (total == 0) {
            return PageResult.of(0, List.of());
        }
        return PageResult.of(total, deliveryOrderMapper.selectBySender(senderId, query));
    }

    @Override
    public OrderDetailVO detail(Long orderId) {
        DeliveryOrder order = deliveryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        Long userId = UserContext.requireUserId();
        String role = UserContext.requireRole();
        boolean isSender = order.getSenderId().equals(userId);
        boolean isRider = order.getRiderId() != null && order.getRiderId().equals(userId);
        boolean isAdmin = ROLE_ADMIN.equals(role);
        if (!isSender && !isRider && !isAdmin) {
            throw new BusinessException(403, "无权查看该订单");
        }
        OrderDetailVO detail = deliveryOrderMapper.selectDetailById(orderId);
        // 签收码是骑手核对的答案，只有寄件人与管理员可见
        if (!isSender && !isAdmin) {
            detail.setSignCode(null);
        }
        return detail;
    }

    /**
     * TODO(#12)：计价服务实现合并后，本方法无需改动，仅确认 PricingService 已由 #12 提供。
     * 当前若仍走占位实现，会抛出 503「计价服务尚未实现」。
     */
    private PricingResult calculateFee(OrderQuoteDTO dto) {        return pricingService.calculate(
                dto.getPickupLongitude(), dto.getPickupLatitude(),
                dto.getDeliveryLongitude(), dto.getDeliveryLatitude(),
                dto.getItemWeight(), LocalDateTime.now());
    }

    private OrderQuoteDTO buildQuote(OrderCreateDTO dto) {
        OrderQuoteDTO quote = new OrderQuoteDTO();
        quote.setPickupLongitude(dto.getPickupLongitude());
        quote.setPickupLatitude(dto.getPickupLatitude());
        quote.setDeliveryLongitude(dto.getDeliveryLongitude());
        quote.setDeliveryLatitude(dto.getDeliveryLatitude());
        quote.setItemWeight(dto.getItemWeight());
        return quote;
    }

    /**
     * 订单号：14 位时间 + 6 位随机数，重复时重试一次（唯一索引兜底）。
     */
    private String generateOrderNo() {
        for (int i = 0; i < 3; i++) {
            String candidate = ORDER_NO_FORMATTER.format(LocalDateTime.now())
                    + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
            if (deliveryOrderMapper.countByOrderNo(candidate) == 0) {
                return candidate;
            }
        }
        throw new IllegalStateException("订单号生成失败，请重试");
    }

    /** 4 位数字签收码 */
    private String generateSignCode() {
        return String.format("%04d", ThreadLocalRandom.current().nextInt(10_000));
    }
}
