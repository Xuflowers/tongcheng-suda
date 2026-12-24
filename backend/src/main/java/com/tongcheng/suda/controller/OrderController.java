package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.OrderCreateDTO;
import com.tongcheng.suda.dto.OrderQueryDTO;
import com.tongcheng.suda.dto.OrderQuoteDTO;
import com.tongcheng.suda.service.OrderService;
import com.tongcheng.suda.vo.OrderCancelVO;
import com.tongcheng.suda.vo.OrderCreateVO;
import com.tongcheng.suda.vo.OrderDetailVO;
import com.tongcheng.suda.vo.OrderListVO;
import com.tongcheng.suda.vo.OrderQuoteVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 下单接口（A10、A11）。
 * 我的订单、订单详情、支付与取消分别在 #8、#6 中实现。
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/quote")
    public Result<OrderQuoteVO> quote(@Valid @RequestBody OrderQuoteDTO dto) {
        return Result.success(orderService.quote(dto));
    }

    @PostMapping
    public Result<OrderCreateVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.create(dto));
    }

    @GetMapping("/my")
    public Result<PageResult<OrderListVO>> myOrders(OrderQueryDTO query) {
        return Result.success(orderService.myOrders(query));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @PostMapping("/{id}/cancel")
    public Result<OrderCancelVO> cancel(@PathVariable Long id,
                                        @RequestBody(required = false) CancelRequest request) {
        String reason = request == null ? null : request.getCancelReason();
        return Result.success(orderService.cancel(id, reason));
    }

    /** 取消原因入参，可为空 */
    @lombok.Data
    public static class CancelRequest {
        private String cancelReason;
    }
}
