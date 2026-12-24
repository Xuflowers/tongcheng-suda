package com.tongcheng.suda.service.impl;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.RiderAuditDTO;
import com.tongcheng.suda.dto.RiderAuditQueryDTO;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import com.tongcheng.suda.service.RiderAuditService;
import com.tongcheng.suda.vo.RiderAuditVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 骑手资质审核实现。
 * 审核只能做一次：已通过或已驳回的记录不允许重复审核，防止刷状态。
 */
@Service
public class RiderAuditServiceImpl implements RiderAuditService {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String AUDIT_PENDING = "PENDING";
    private static final String AUDIT_APPROVED = "APPROVED";
    private static final String AUDIT_REJECTED = "REJECTED";

    private final RiderProfileMapper riderProfileMapper;

    public RiderAuditServiceImpl(RiderProfileMapper riderProfileMapper) {
        this.riderProfileMapper = riderProfileMapper;
    }

    @Override
    public PageResult<RiderAuditVO> page(RiderAuditQueryDTO query) {
        UserContext.requireRole(ROLE_ADMIN, "仅平台管理员可查看骑手审核列表");
        long total = riderProfileMapper.countAudit(query);
        if (total == 0) {
            return PageResult.of(0, List.of());
        }
        return PageResult.of(total, riderProfileMapper.selectAuditPage(query));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long userId, RiderAuditDTO dto) {
        UserContext.requireRole(ROLE_ADMIN, "仅平台管理员可审核骑手");
        RiderProfile profile = riderProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(404, "骑手资质不存在");
        }
        if (!AUDIT_PENDING.equals(profile.getAuditStatus())) {
            throw new BusinessException(409, "该骑手已审核，不能重复审核");
        }
        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        String remark = dto.getRemark() == null ? "" : dto.getRemark().trim();
        if (!approved && !StringUtils.hasText(remark)) {
            throw new BusinessException(400, "驳回时必须填写原因");
        }
        // 驳回时强制关闭接单开关，避免审核状态与接单资格不一致
        riderProfileMapper.updateAudit(userId,
                approved ? AUDIT_APPROVED : AUDIT_REJECTED,
                remark,
                approved ? profile.getAcceptEnabled() : 0);
    }
}
