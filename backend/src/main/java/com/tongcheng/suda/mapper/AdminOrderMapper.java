package com.tongcheng.suda.mapper;

import com.tongcheng.suda.dto.AdminOrderDetail;
import com.tongcheng.suda.dto.AdminOrderRow;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端订单监控持久层接口，SQL 全部写在 AdminOrderMapper.xml 中（见 ADR 0001）。
 * 查询联表带出寄件人手机号与骑手姓名。
 */
public interface AdminOrderMapper {

    long countAdminOrders(@Param("status") String status,
                          @Param("senderPhone") String senderPhone,
                          @Param("riderId") Long riderId,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);

    List<AdminOrderRow> selectAdminOrders(@Param("status") String status,
                                          @Param("senderPhone") String senderPhone,
                                          @Param("riderId") Long riderId,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime,
                                          @Param("offset") int offset,
                                          @Param("size") int size);

    AdminOrderDetail selectAdminOrderDetail(@Param("id") Long id);
}
