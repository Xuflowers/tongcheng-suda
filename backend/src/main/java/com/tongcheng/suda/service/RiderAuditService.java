package com.tongcheng.suda.service;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.dto.RiderAuditDTO;
import com.tongcheng.suda.dto.RiderAuditQueryDTO;
import com.tongcheng.suda.vo.RiderAuditVO;

/**
 * 管理端骑手资质审核业务接口（SPEC F05）。
 */
public interface RiderAuditService {

    /** 骑手审核列表，待审核排在最前（A16） */
    PageResult<RiderAuditVO> page(RiderAuditQueryDTO query);

    /** 审核通过或驳回（A17） */
    void audit(Long userId, RiderAuditDTO dto);
}
