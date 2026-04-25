package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.FarmerDTO;
import com.poverty.entity.Farmer;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.FarmerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
public class FarmerService {

    @Autowired
    private FarmerMapper farmerMapper;

    public PageResult<Farmer> getFarmerPage(Long current, Long size, String realName, String village, String povertyLevel, Integer status) {
        Page<Farmer> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(realName), Farmer::getRealName, realName)
               .like(StringUtils.hasText(village), Farmer::getVillage, village)
               .eq(StringUtils.hasText(povertyLevel), Farmer::getPovertyLevel, povertyLevel)
               .eq(status != null, Farmer::getStatus, status)
               .orderByDesc(Farmer::getCreateTime);
        
        Page<Farmer> result = farmerMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public Farmer getFarmerById(Long id) {
        Farmer farmer = farmerMapper.selectById(id);
        if (farmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        return farmer;
    }

    public Farmer getFarmerByUserId(Long userId) {
        return farmerMapper.selectOne(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getUserId, userId)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createFarmer(FarmerDTO farmerDTO) {
        log.info("创建农户信息: realName={}", farmerDTO.getRealName());
        
        if (farmerDTO.getUserId() != null) {
            Farmer existFarmer = getFarmerByUserId(farmerDTO.getUserId());
            if (existFarmer != null) {
                throw new BusinessException(ErrorCode.FARMER_ALREADY_EXISTS);
            }
        }
        
        Farmer farmer = new Farmer();
        BeanUtil.copyProperties(farmerDTO, farmer);
        farmer.setStatus(farmerDTO.getStatus() != null ? farmerDTO.getStatus() : 1);
        
        farmerMapper.insert(farmer);
        log.info("农户信息创建成功: id={}", farmer.getId());
        return farmer.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateFarmer(FarmerDTO farmerDTO) {
        log.info("更新农户信息: id={}", farmerDTO.getId());
        
        Farmer existFarmer = farmerMapper.selectById(farmerDTO.getId());
        if (existFarmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        
        Farmer farmer = new Farmer();
        BeanUtil.copyProperties(farmerDTO, farmer);
        farmer.setId(farmerDTO.getId());
        
        farmerMapper.updateById(farmer);
        log.info("农户信息更新成功: id={}", farmer.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteFarmer(Long id) {
        log.info("删除农户信息: id={}", id);
        
        Farmer existFarmer = farmerMapper.selectById(id);
        if (existFarmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        
        farmerMapper.deleteById(id);
        log.info("农户信息删除成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新农户状态: id={}, status={}", id, status);
        
        Farmer existFarmer = farmerMapper.selectById(id);
        if (existFarmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        
        Farmer farmer = new Farmer();
        farmer.setId(id);
        farmer.setStatus(status);
        
        farmerMapper.updateById(farmer);
        log.info("农户状态更新成功: id={}", id);
    }

    public List<Farmer> getFarmersByPovertyLevel(String povertyLevel) {
        return farmerMapper.selectList(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getPovertyLevel, povertyLevel)
                        .eq(Farmer::getStatus, 1)
                        .orderByDesc(Farmer::getCreateTime)
        );
    }

    public long getFarmerCount() {
        return farmerMapper.selectCount(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getStatus, 1)
        );
    }

    public long getFarmerCountByPovertyLevel(String povertyLevel) {
        return farmerMapper.selectCount(
                new LambdaQueryWrapper<Farmer>()
                        .eq(Farmer::getPovertyLevel, povertyLevel)
                        .eq(Farmer::getStatus, 1)
        );
    }
}
