package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.AdminOrderDetail;
import com.tongcheng.suda.dto.AdminOrderRow;
import com.tongcheng.suda.service.AdminOrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 管理端订单监控接口：多条件分页查询与订单详情。
 * 当前管理员由 JWT 拦截器解析后放入 UserContext。
 */
@RestController
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public Result<PageResult<AdminOrderRow>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String senderPhone,
            @RequestParam(required = false) Long riderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        UserContext.requireUserId();
        return Result.success(adminOrderService.list(status, senderPhone, riderId, startDate, endDate,
                page, size));
    }

    @GetMapping("/{id}")
    public Result<AdminOrderDetail> detail(@PathVariable("id") Long orderId) {
        UserContext.requireUserId();
        return Result.success(adminOrderService.detail(orderId));
    }
}
