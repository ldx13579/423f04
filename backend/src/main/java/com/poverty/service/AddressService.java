package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.poverty.dto.AddressDTO;
import com.poverty.entity.Address;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.AddressMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class AddressService {

    @Autowired
    private AddressMapper addressMapper;

    public List<Address> getAddressList(Long userId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .eq(Address::getStatus, 1)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreateTime)
        );
    }

    public Address getDefaultAddress(Long userId) {
        return addressMapper.selectOne(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .eq(Address::getIsDefault, 1)
                        .eq(Address::getStatus, 1)
        );
    }

    public Address getAddressById(Long id, Long userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }
        return address;
    }

    public Address getAddressById(Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null) {
            throw new BusinessException("收货地址不存在");
        }
        return address;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createAddress(Long userId, AddressDTO dto) {
        log.info("创建收货地址: userId={}", userId);
        
        Address address = new Address();
        BeanUtil.copyProperties(dto, address);
        address.setUserId(userId);
        address.setStatus(1);
        
        if (dto.getProvince() != null && dto.getCity() != null && dto.getDistrict() != null && dto.getDetailAddress() != null) {
            address.setFullAddress(dto.getProvince() + dto.getCity() + dto.getDistrict() + dto.getDetailAddress());
        } else if (dto.getDetailAddress() != null) {
            address.setFullAddress(dto.getDetailAddress());
        }
        
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            cancelOtherDefault(userId);
        }
        
        addressMapper.insert(address);
        log.info("收货地址创建成功: id={}", address.getId());
        return address.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, AddressDTO dto) {
        log.info("更新收货地址: id={}, userId={}", dto.getId(), userId);
        
        Address existAddress = getAddressById(dto.getId(), userId);
        if (existAddress == null) {
            throw new BusinessException("收货地址不存在");
        }
        
        Address address = new Address();
        BeanUtil.copyProperties(dto, address);
        address.setId(dto.getId());
        address.setUserId(userId);
        
        if (dto.getProvince() != null && dto.getCity() != null && dto.getDistrict() != null && dto.getDetailAddress() != null) {
            address.setFullAddress(dto.getProvince() + dto.getCity() + dto.getDistrict() + dto.getDetailAddress());
        }
        
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            cancelOtherDefault(userId);
        }
        
        addressMapper.updateById(address);
        log.info("收货地址更新成功: id={}", address.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long id) {
        log.info("删除收货地址: id={}, userId={}", id, userId);
        
        Address existAddress = getAddressById(id, userId);
        if (existAddress == null) {
            throw new BusinessException("收货地址不存在");
        }
        
        addressMapper.deleteById(id);
        log.info("收货地址删除成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long id) {
        log.info("设置默认地址: id={}, userId={}", id, userId);
        
        Address existAddress = getAddressById(id, userId);
        if (existAddress == null) {
            throw new BusinessException("收货地址不存在");
        }
        
        cancelOtherDefault(userId);
        
        Address address = new Address();
        address.setId(id);
        address.setIsDefault(1);
        addressMapper.updateById(address);
        
        log.info("默认地址设置成功: id={}", id);
    }

    private void cancelOtherDefault(Long userId) {
        addressMapper.update(null,
                new LambdaUpdateWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .eq(Address::getIsDefault, 1)
                        .set(Address::getIsDefault, 0)
        );
    }
}
