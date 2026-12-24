package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.User;
import org.apache.ibatis.annotations.Param;

/**
 * 账号持久层接口，SQL 全部写在 UserMapper.xml 中（见 ADR 0001）。
 */
public interface UserMapper {

    User selectById(@Param("id") Long id);

    User selectByPhone(@Param("phone") String phone);

    /**
     * 新增账号，主键回填到入参对象的 id 上。
     */
    int insert(User user);
}
