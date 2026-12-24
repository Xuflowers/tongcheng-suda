package com.tongcheng.suda.service;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.dto.OrderCreateDTO;
import com.tongcheng.suda.dto.OrderQueryDTO;
import com.tongcheng.suda.dto.OrderQuoteDTO;
import com.tongcheng.suda.vo.OrderCancelVO;
import com.tongcheng.suda.vo.OrderCreateVO;
import com.tongcheng.suda.vo.OrderDetailVO;
import com.tongcheng.suda.vo.OrderListVO;
import com.tongcheng.suda.vo.OrderQuoteVO;

/**
 * 下单业务接口（SPEC F03、F06）。
 */
public interface OrderService {

    /** 费用试算，不落库（A10） */
    OrderQuoteVO quote(OrderQuoteDTO dto);

    /** 创建订单，生成订单号与签收码，价格按当时规则定格（A11） */
    OrderCreateVO create(OrderCreateDTO dto);

    /** 取消订单，仅待接单阶段可取消，已支付则记录应退金额（A15） */
    OrderCancelVO cancel(Long orderId, String cancelReason);

    /** 寄件人查看自己的订单列表（A12） */
    PageResult<OrderListVO> myOrders(OrderQueryDTO query);

    /** 订单详情，寄件人 / 接单骑手 / 管理员可看（A13） */
    OrderDetailVO detail(Long orderId);
}
