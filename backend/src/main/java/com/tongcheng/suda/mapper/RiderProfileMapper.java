package com.tongcheng.suda.mapper;

import com.tongcheng.suda.dto.RiderAuditQueryDTO;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.vo.RiderAuditVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 骑手资质持久层接口，SQL 全部写在 RiderProfileMapper.xml 中（见 ADR 0001）。
 */
public interface RiderProfileMapper {

    RiderProfile selectByUserId(@Param("userId") Long userId);

    int insert(RiderProfile profile);

    /** 管理端审核列表，按条件分页，联表取账号手机号与昵称 */
    List<RiderAuditVO> selectAuditPage(@Param("query") RiderAuditQueryDTO query);

    long countAudit(@Param("query") RiderAuditQueryDTO query);

    /** 写入审核结果；驳回时同时关闭接单开关 */
    int updateAudit(@Param("userId") Long userId,
                    @Param("auditStatus") String auditStatus,
                    @Param("auditRemark") String auditRemark,
                    @Param("acceptEnabled") Integer acceptEnabled);

    int incrementAcceptCount(@Param("userId") Long userId);

    int incrementViolationCount(@Param("userId") Long userId);

    int updateAcceptEnabled(@Param("userId") Long userId, @Param("enabled") Integer enabled);
}
