package com.tongcheng.suda.service;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.dto.AdminOrderDetail;
import com.tongcheng.suda.dto.AdminOrderRow;
import com.tongcheng.suda.mapper.AdminOrderMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端订单监控：按状态、寄件人手机号、骑手与下单日期组合筛选，外加完整订单详情。
 * 日期区间包含起止两天的全天。
 */
@Service
public class AdminOrderService {

    private static final int PAGE_SIZE_LIMIT = 100;

    private final AdminOrderMapper adminOrderMapper;

    public AdminOrderService(AdminOrderMapper adminOrderMapper) {
        this.adminOrderMapper = adminOrderMapper;
    }

    public PageResult<AdminOrderRow> list(String status, String senderPhone, Long riderId,
                                          LocalDate startDate, LocalDate endDate,
                                          int page, int size) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(400, "开始日期不能晚于结束日期");
        }
        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : endDate.plusDays(1).atStartOfDay();

        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), PAGE_SIZE_LIMIT);
        long total = adminOrderMapper.countAdminOrders(status, senderPhone, riderId, startTime, endTime);
        List<AdminOrderRow> list = total == 0
                ? List.of()
                : adminOrderMapper.selectAdminOrders(status, senderPhone, riderId, startTime, endTime,
                        (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, list);
    }

    public AdminOrderDetail detail(Long orderId) {
        AdminOrderDetail detail = adminOrderMapper.selectAdminOrderDetail(orderId);
        if (detail == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return detail;
    }
}
