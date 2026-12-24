package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.RiderProfile;
import org.apache.ibatis.annotations.Param;

/**
 * 骑手资质持久层接口。
 */
public interface RiderProfileMapper {

    RiderProfile selectByUserId(@Param("userId") Long userId);

    int insert(RiderProfile profile);
}
