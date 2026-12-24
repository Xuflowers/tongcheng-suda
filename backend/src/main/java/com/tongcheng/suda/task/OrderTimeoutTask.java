package com.tongcheng.suda.task;

import com.tongcheng.suda.service.OrderTimeoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每分钟扫描一次待接单订单并关闭超时订单。
 */
@Component
@ConditionalOnProperty(name = "tongcheng.timeout.enabled", havingValue = "true", matchIfMissing = true)
public class OrderTimeoutTask {

    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutTask.class);

    private final OrderTimeoutService orderTimeoutService;

    public OrderTimeoutTask(OrderTimeoutService orderTimeoutService) {
        this.orderTimeoutService = orderTimeoutService;
    }

    @Scheduled(fixedDelay = 60_000)
    public void closeExpiredOrders() {
        int closed = orderTimeoutService.closeExpiredOrders();
        if (closed > 0) {
            log.info("超时关闭 {} 笔无人接单的订单", closed);
        }
    }
}
