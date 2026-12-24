package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.AddressDTO;
import com.tongcheng.suda.vo.AddressVO;

import java.util.List;

/**
 * 地址簿业务接口。
 */
public interface AddressService {

    /** 当前账号的地址列表，默认地址排在最前 */
    List<AddressVO> list();

    /** 新增地址，返回地址 ID；首个地址自动设为默认 */
    Long create(AddressDTO dto);

    /** 修改地址，校验归属 */
    void update(Long id, AddressDTO dto);

    /** 删除地址，校验归属 */
    void delete(Long id);

    /** 设为默认地址，同账号其余地址取消默认 */
    void setDefault(Long id);
}
