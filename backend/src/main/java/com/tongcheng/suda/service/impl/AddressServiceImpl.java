package com.tongcheng.suda.service.impl;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.AddressDTO;
import com.tongcheng.suda.entity.AddressBook;
import com.tongcheng.suda.mapper.AddressBookMapper;
import com.tongcheng.suda.service.AddressService;
import com.tongcheng.suda.vo.AddressVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 地址簿业务实现。
 * 三个不变量：地址只能被本人操作、同账号最多一个默认地址、首个地址自动成为默认。
 */
@Service
public class AddressServiceImpl implements AddressService {

    private static final int DEFAULT_YES = 1;
    private static final int DEFAULT_NO = 0;

    private final AddressBookMapper addressBookMapper;

    public AddressServiceImpl(AddressBookMapper addressBookMapper) {
        this.addressBookMapper = addressBookMapper;
    }

    @Override
    public List<AddressVO> list() {
        return addressBookMapper.selectByUserId(UserContext.requireUserId())
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(AddressDTO dto) {
        Long userId = UserContext.requireUserId();
        // 账号下还没有地址时，第一条无条件设为默认，避免下单页选不到默认地址
        boolean firstAddress = addressBookMapper.countByUserId(userId) == 0;
        boolean asDefault = firstAddress || DEFAULT_YES == normalize(dto.getIsDefault());
        if (asDefault) {
            addressBookMapper.clearDefault(userId);
        }

        AddressBook address = new AddressBook();
        address.setUserId(userId);
        address.setContactName(dto.getContactName());
        address.setContactPhone(dto.getContactPhone());
        address.setDetailAddress(dto.getDetailAddress());
        address.setLongitude(dto.getLongitude());
        address.setLatitude(dto.getLatitude());
        address.setIsDefault(asDefault ? DEFAULT_YES : DEFAULT_NO);
        addressBookMapper.insert(address);
        return address.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, AddressDTO dto) {
        AddressBook exists = requireOwned(id);
        if (DEFAULT_YES == normalize(dto.getIsDefault())) {
            addressBookMapper.clearDefault(exists.getUserId());
        }
        AddressBook address = new AddressBook();
        address.setId(id);
        address.setUserId(exists.getUserId());
        address.setContactName(dto.getContactName());
        address.setContactPhone(dto.getContactPhone());
        address.setDetailAddress(dto.getDetailAddress());
        address.setLongitude(dto.getLongitude());
        address.setLatitude(dto.getLatitude());
        address.setIsDefault(normalize(dto.getIsDefault()));
        addressBookMapper.update(address);
    }

    @Override
    public void delete(Long id) {
        requireOwned(id);
        addressBookMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        AddressBook exists = requireOwned(id);
        addressBookMapper.clearDefault(exists.getUserId());
        addressBookMapper.markDefault(id);
    }

    /**
     * 校验地址存在且属于当前登录账号，否则 403。
     */
    private AddressBook requireOwned(Long id) {
        AddressBook address = addressBookMapper.selectById(id);
        if (address == null) {
            throw new BusinessException(404, "地址不存在或已删除");
        }
        if (!address.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException(403, "无权操作他人的地址");
        }
        return address;
    }

    private int normalize(Integer value) {
        return value != null && value == DEFAULT_YES ? DEFAULT_YES : DEFAULT_NO;
    }

    private AddressVO toVO(AddressBook address) {
        return AddressVO.builder()
                .id(address.getId())
                .contactName(address.getContactName())
                .contactPhone(address.getContactPhone())
                .detailAddress(address.getDetailAddress())
                .longitude(address.getLongitude())
                .latitude(address.getLatitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}
