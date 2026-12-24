package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.service.PaymentService;
import com.tongcheng.suda.vo.PaymentResultVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 模拟支付接口（A14）。
 */
@RestController
@RequestMapping("/orders")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{id}/pay")
    public Result<PaymentResultVO> pay(@PathVariable Long id) {
        return Result.success(paymentService.pay(id));
    }
}
