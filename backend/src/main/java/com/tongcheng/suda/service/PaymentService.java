package com.tongcheng.suda.service;

import com.tongcheng.suda.vo.PaymentResultVO;

/**
 * 模拟支付业务接口（SPEC F04 / A14）。
 */
public interface PaymentService {

    /**
     * 全额模拟支付。重复调用返回首次支付结果，不重复写流水。
     */
    PaymentResultVO pay(Long orderId);
}
