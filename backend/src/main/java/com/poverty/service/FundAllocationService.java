package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.FundAllocationDTO;
import com.poverty.entity.FundAllocation;
import com.poverty.entity.PovertyProject;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.FundAllocationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class FundAllocationService {

    @Autowired
    private FundAllocationMapper allocationMapper;

    @Autowired
    private PovertyProjectService projectService;

    public PageResult<FundAllocation> getPage(Long current, Long size, Long projectId, 
            String approvalStatus, String allocationNo) {
        Page<FundAllocation> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FundAllocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(projectId != null, FundAllocation::getProjectId, projectId)
               .eq(StringUtils.hasText(approvalStatus), FundAllocation::getApprovalStatus, approvalStatus)
               .like(StringUtils.hasText(allocationNo), FundAllocation::getAllocationNo, allocationNo)
               .eq(FundAllocation::getStatus, 1)
               .orderByDesc(FundAllocation::getAllocationDate);
        
        Page<FundAllocation> result = allocationMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public FundAllocation getById(Long id) {
        FundAllocation allocation = allocationMapper.selectById(id);
        if (allocation == null) {
            throw new BusinessException("资金拨付记录不存在");
        }
        return allocation;
    }

    public List<FundAllocation> getByProjectId(Long projectId) {
        return allocationMapper.selectList(
                new LambdaQueryWrapper<FundAllocation>()
                        .eq(FundAllocation::getProjectId, projectId)
                        .eq(FundAllocation::getStatus, 1)
                        .eq(FundAllocation::getApprovalStatus, "APPROVED")
                        .orderByDesc(FundAllocation::getAllocationDate)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(FundAllocationDTO dto) {
        log.info("创建资金拨付记录: projectId={}", dto.getProjectId());
        
        PovertyProject project = projectService.getProjectById(dto.getProjectId());
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        BigDecimal availableBudget = project.getTotalBudget()
                .subtract(project.getAllocatedAmount())
                .subtract(getTotalFrozenByProject(dto.getProjectId()));
        
        if (availableBudget.compareTo(dto.getAmount()) < 0) {
            throw new BusinessException(ErrorCode.FUNDS_INSUFFICIENT);
        }
        
        FundAllocation allocation = new FundAllocation();
        BeanUtil.copyProperties(dto, allocation);
        
        allocation.setAllocationNo("FA" + IdUtil.getSnowflakeNextIdStr());
        allocation.setApprovalStatus(dto.getApprovalStatus() != null ? dto.getApprovalStatus() : "PENDING");
        allocation.setFrozenAmount(dto.getAmount());
        allocation.setStatus(1);
        
        allocationMapper.insert(allocation);
        log.info("资金拨付记录创建成功（已冻结）: id={}, frozenAmount={}", allocation.getId(), allocation.getFrozenAmount());
        return allocation.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(FundAllocationDTO dto) {
        log.info("更新资金拨付记录: id={}", dto.getId());
        
        FundAllocation existAllocation = allocationMapper.selectById(dto.getId());
        if (existAllocation == null) {
            throw new BusinessException("资金拨付记录不存在");
        }
        
        if ("APPROVED".equals(existAllocation.getApprovalStatus())) {
            throw new BusinessException("已审批的记录无法修改");
        }
        
        FundAllocation allocation = new FundAllocation();
        BeanUtil.copyProperties(dto, allocation);
        allocation.setId(dto.getId());
        
        allocationMapper.updateById(allocation);
        log.info("资金拨付记录更新成功: id={}", allocation.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除资金拨付记录: id={}", id);
        
        FundAllocation existAllocation = allocationMapper.selectById(id);
        if (existAllocation == null) {
            throw new BusinessException("资金拨付记录不存在");
        }
        
        if ("APPROVED".equals(existAllocation.getApprovalStatus())) {
            throw new BusinessException("已审批的记录无法删除");
        }
        
        allocationMapper.deleteById(id);
        log.info("资金拨付记录删除成功: id={}, 冻结金额已解冻", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String approver, String approvalComment, Boolean isApproved) {
        log.info("审批资金拨付记录: id={}, isApproved={}", id, isApproved);
        
        FundAllocation existAllocation = allocationMapper.selectById(id);
        if (existAllocation == null) {
            throw new BusinessException("资金拨付记录不存在");
        }
        
        if (!"PENDING".equals(existAllocation.getApprovalStatus())) {
            throw new BusinessException("该记录已审批");
        }
        
        FundAllocation allocation = new FundAllocation();
        allocation.setId(id);
        allocation.setApprovalStatus(isApproved ? "APPROVED" : "REJECTED");
        allocation.setApprover(approver);
        allocation.setApprovalTime(LocalDateTime.now());
        allocation.setApprovalComment(approvalComment);
        allocation.setFrozenAmount(BigDecimal.ZERO);
        
        allocationMapper.updateById(allocation);
        
        if (isApproved) {
            projectService.addAllocatedAmount(existAllocation.getProjectId(), existAllocation.getAmount());
            log.info("资金拨付审批通过: id={}, 已拨付金额已更新", id);
        } else {
            log.info("资金拨付审批拒绝: id={}, 冻结金额已解冻", id);
        }
        
        log.info("资金拨付记录审批完成: id={}", id);
    }

    public BigDecimal getTotalAllocatedByProject(Long projectId) {
        List<FundAllocation> allocations = allocationMapper.selectList(
                new LambdaQueryWrapper<FundAllocation>()
                        .eq(FundAllocation::getProjectId, projectId)
                        .eq(FundAllocation::getApprovalStatus, "APPROVED")
                        .eq(FundAllocation::getStatus, 1)
        );
        
        return allocations.stream()
                .map(FundAllocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalFrozenByProject(Long projectId) {
        List<FundAllocation> allocations = allocationMapper.selectList(
                new LambdaQueryWrapper<FundAllocation>()
                        .eq(FundAllocation::getProjectId, projectId)
                        .eq(FundAllocation::getApprovalStatus, "PENDING")
                        .eq(FundAllocation::getStatus, 1)
                        .gt(FundAllocation::getFrozenAmount, BigDecimal.ZERO)
        );
        
        return allocations.stream()
                .map(a -> a.getFrozenAmount() != null ? a.getFrozenAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
