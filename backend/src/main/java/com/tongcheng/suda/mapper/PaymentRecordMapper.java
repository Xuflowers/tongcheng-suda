package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.PaymentRecord;
import org.apache.ibatis.annotations.Param;

/**
 * 支付流水持久层接口。
 */
public interface PaymentRecordMapper {

    int insert(PaymentRecord record);

    PaymentRecord selectByOrderId(@Param("orderId") Long orderId);
}
