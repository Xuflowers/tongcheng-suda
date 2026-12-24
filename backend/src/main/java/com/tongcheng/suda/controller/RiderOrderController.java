package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.CurrentUser;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.OrderSummary;
import com.tongcheng.suda.dto.PageResult;
import com.tongcheng.suda.dto.RiderOrderDetail;
import com.tongcheng.suda.dto.SignRequest;
import com.tongcheng.suda.service.RiderOrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 骑手侧订单接口：抢单大厅与抢单。
 * 登录态尚未由账号模块提供，暂时以 X-User-Id 请求头标识当前骑手。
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
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sort) {
        CurrentUser.require(userId);
        return Result.success(riderOrderService.pool(userId, page, size, sort));
    }

    @PostMapping("/{id}/accept")
    public Result<OrderSummary> accept(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                       @PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.accept(orderId, CurrentUser.require(userId)));
    }

    @GetMapping
    public Result<PageResult<OrderSummary>> myOrders(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(riderOrderService.myOrders(CurrentUser.require(userId), status, page, size));
    }

    @GetMapping("/{id}")
    public Result<RiderOrderDetail> detail(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                           @PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.detail(orderId, CurrentUser.require(userId)));
    }

    @PostMapping("/{id}/pickup")
    public Result<OrderSummary> pickUp(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                       @PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.pickUp(orderId, CurrentUser.require(userId)));
    }

    @PostMapping("/{id}/sign")
    public Result<OrderSummary> sign(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                     @PathVariable("id") Long orderId,
                                     @Valid @RequestBody SignRequest request) {
        return Result.success(riderOrderService.sign(orderId, CurrentUser.require(userId), request.getSignCode()));
    }

    @PostMapping("/{id}/abandon")
    public Result<OrderSummary> abandon(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                        @PathVariable("id") Long orderId) {
        return Result.success(riderOrderService.abandon(orderId, CurrentUser.require(userId)));
    }
}
