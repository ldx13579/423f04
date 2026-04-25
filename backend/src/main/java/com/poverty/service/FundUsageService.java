package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.FundUsageDTO;
import com.poverty.entity.FundAllocation;
import com.poverty.entity.FundUsage;
import com.poverty.entity.PovertyProject;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.FundUsageMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class FundUsageService {

    @Autowired
    private FundUsageMapper usageMapper;

    @Autowired
    private FundAllocationService allocationService;

    @Autowired
    private PovertyProjectService projectService;

    public PageResult<FundUsage> getPage(Long current, Long size, Long projectId, Long allocationId) {
        Page<FundUsage> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FundUsage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(projectId != null, FundUsage::getProjectId, projectId)
               .eq(allocationId != null, FundUsage::getAllocationId, allocationId)
               .eq(FundUsage::getStatus, 1)
               .orderByDesc(FundUsage::getUsageDate);
        
        Page<FundUsage> result = usageMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public FundUsage getById(Long id) {
        FundUsage usage = usageMapper.selectById(id);
        if (usage == null) {
            throw new BusinessException("资金使用记录不存在");
        }
        return usage;
    }

    public List<FundUsage> getByProjectId(Long projectId) {
        return usageMapper.selectList(
                new LambdaQueryWrapper<FundUsage>()
                        .eq(FundUsage::getProjectId, projectId)
                        .eq(FundUsage::getStatus, 1)
                        .orderByDesc(FundUsage::getUsageDate)
        );
    }

    public List<FundUsage> getByAllocationId(Long allocationId) {
        return usageMapper.selectList(
                new LambdaQueryWrapper<FundUsage>()
                        .eq(FundUsage::getAllocationId, allocationId)
                        .eq(FundUsage::getStatus, 1)
                        .orderByDesc(FundUsage::getUsageDate)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(FundUsageDTO dto) {
        log.info("创建资金使用记录: allocationId={}", dto.getAllocationId());
        
        FundAllocation allocation = allocationService.getById(dto.getAllocationId());
        if (allocation == null) {
            throw new BusinessException("资金拨付记录不存在");
        }
        
        if (!"APPROVED".equals(allocation.getApprovalStatus())) {
            throw new BusinessException("资金尚未审批通过，无法使用");
        }
        
        BigDecimal usedAmount = getTotalUsedByAllocation(dto.getAllocationId());
        BigDecimal availableAmount = allocation.getAmount().subtract(usedAmount);
        
        if (availableAmount.compareTo(dto.getAmount()) < 0) {
            throw new BusinessException("可使用资金不足，剩余：" + availableAmount + "元");
        }
        
        FundUsage usage = new FundUsage();
        BeanUtil.copyProperties(dto, usage);
        usage.setStatus(1);
        
        usageMapper.insert(usage);
        
        projectService.addUsedAmount(dto.getProjectId(), dto.getAmount());
        
        log.info("资金使用记录创建成功: id={}", usage.getId());
        return usage.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(FundUsageDTO dto) {
        log.info("更新资金使用记录: id={}", dto.getId());
        
        FundUsage existUsage = usageMapper.selectById(dto.getId());
        if (existUsage == null) {
            throw new BusinessException("资金使用记录不存在");
        }
        
        FundUsage usage = new FundUsage();
        BeanUtil.copyProperties(dto, usage);
        usage.setId(dto.getId());
        
        usageMapper.updateById(usage);
        log.info("资金使用记录更新成功: id={}", usage.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除资金使用记录: id={}", id);
        
        FundUsage existUsage = usageMapper.selectById(id);
        if (existUsage == null) {
            throw new BusinessException("资金使用记录不存在");
        }
        
        usageMapper.deleteById(id);
        log.info("资金使用记录删除成功: id={}", id);
    }

    public BigDecimal getTotalUsedByAllocation(Long allocationId) {
        List<FundUsage> usages = usageMapper.selectList(
                new LambdaQueryWrapper<FundUsage>()
                        .eq(FundUsage::getAllocationId, allocationId)
                        .eq(FundUsage::getStatus, 1)
        );
        
        return usages.stream()
                .map(FundUsage::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalUsedByProject(Long projectId) {
        List<FundUsage> usages = usageMapper.selectList(
                new LambdaQueryWrapper<FundUsage>()
                        .eq(FundUsage::getProjectId, projectId)
                        .eq(FundUsage::getStatus, 1)
        );
        
        return usages.stream()
                .map(FundUsage::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
