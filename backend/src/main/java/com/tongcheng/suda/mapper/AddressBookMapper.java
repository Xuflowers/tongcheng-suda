package com.tongcheng.suda.mapper;

import com.tongcheng.suda.entity.AddressBook;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 地址簿持久层接口。
 */
public interface AddressBookMapper {

    List<AddressBook> selectByUserId(@Param("userId") Long userId);

    AddressBook selectById(@Param("id") Long id);

    int countByUserId(@Param("userId") Long userId);

    int insert(AddressBook address);

    int update(AddressBook address);

    int deleteById(@Param("id") Long id);

    /** 把该账号下所有地址的默认标记清零 */
    int clearDefault(@Param("userId") Long userId);

    /** 把指定地址设为默认 */
    int markDefault(@Param("id") Long id);
}
