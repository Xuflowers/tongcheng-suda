package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.OrderSummary;
import com.tongcheng.suda.dto.RiderOrderDetail;
import com.tongcheng.suda.dto.SignRequest;
import com.tongcheng.suda.service.RiderOrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 骑手侧订单接口：抢单大厅、抢单、取送签、我的配送与详情。
 * 当前骑手由 JWT 拦截器解析后放入 UserContext。
 */
@RestController
@RequestMapping("/rider/orders")
public class RiderOrderController {

    private final RiderOrderService riderOrderService;

    public RiderOrderController(RiderOrderService riderOrderService) {
        this.riderOrderService = riderOrderService;
    }

    @GetMapping("/pool")
    public Result<PageResult<OrderSummary>> pool(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sort) {
        return Result.success(riderOrderService.pool(UserContext.requireUserId(), page, size, sort));
    }

    @PostMapping("/{id}/accept")
    public Result<OrderSummary> accept(@PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.accept(orderId, UserContext.requireUserId()));
    }

    @GetMapping
    public Result<PageResult<OrderSummary>> myOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(riderOrderService.myOrders(UserContext.requireUserId(), status, page, size));
    }

    @GetMapping("/{id}")
    public Result<RiderOrderDetail> detail(@PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.detail(orderId, UserContext.requireUserId()));
    }

    @PostMapping("/{id}/pickup")
    public Result<OrderSummary> pickUp(@PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.pickUp(orderId, UserContext.requireUserId()));
    }

    @PostMapping("/{id}/sign")
    public Result<OrderSummary> sign(@PathVariable("id") Long orderId,
                                     @Valid @RequestBody SignRequest request) {
        return Result.success(riderOrderService.sign(orderId, UserContext.requireUserId(),
                request.getSignCode()));
    }

    @PostMapping("/{id}/abandon")
    public Result<OrderSummary> abandon(@PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.abandon(orderId, UserContext.requireUserId()));
    }
}
