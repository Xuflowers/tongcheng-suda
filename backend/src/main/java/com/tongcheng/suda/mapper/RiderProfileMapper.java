package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.RiderProfile;
import org.apache.ibatis.annotations.Param;

/**
 * 骑手资质持久层接口，SQL 全部写在 RiderProfileMapper.xml 中（见 ADR 0001）。
 */
public interface RiderProfileMapper {

    RiderProfile selectByUserId(@Param("userId") Long userId);

    int incrementAcceptCount(@Param("userId") Long userId);

    int incrementViolationCount(@Param("userId") Long userId);

    int updateAcceptEnabled(@Param("userId") Long userId, @Param("enabled") Integer enabled);
}
