package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.AssistanceHistoryDTO;
import com.poverty.entity.AssistanceHistory;
import com.poverty.entity.Farmer;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.AssistanceHistoryMapper;
import com.poverty.mapper.FarmerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class AssistanceHistoryService {

    @Autowired
    private AssistanceHistoryMapper assistanceHistoryMapper;

    @Autowired
    private FarmerMapper farmerMapper;

    public PageResult<AssistanceHistory> getHistoryPage(Long current, Long size, Long farmerId, 
            String assistanceType, String assistanceUnit) {
        Page<AssistanceHistory> page = new Page<>(current, size);
        
        LambdaQueryWrapper<AssistanceHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(farmerId != null, AssistanceHistory::getFarmerId, farmerId)
               .eq(StringUtils.hasText(assistanceType), AssistanceHistory::getAssistanceType, assistanceType)
               .like(StringUtils.hasText(assistanceUnit), AssistanceHistory::getAssistanceUnit, assistanceUnit)
               .eq(AssistanceHistory::getStatus, 1)
               .orderByDesc(AssistanceHistory::getAssistanceDate);
        
        Page<AssistanceHistory> result = assistanceHistoryMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public AssistanceHistory getHistoryById(Long id) {
        AssistanceHistory history = assistanceHistoryMapper.selectById(id);
        if (history == null) {
            throw new BusinessException("帮扶历史记录不存在");
        }
        return history;
    }

    public List<AssistanceHistory> getHistoryByFarmerId(Long farmerId) {
        return assistanceHistoryMapper.selectList(
                new LambdaQueryWrapper<AssistanceHistory>()
                        .eq(AssistanceHistory::getFarmerId, farmerId)
                        .eq(AssistanceHistory::getStatus, 1)
                        .orderByDesc(AssistanceHistory::getAssistanceDate)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createHistory(AssistanceHistoryDTO dto) {
        log.info("创建帮扶历史记录: farmerId={}", dto.getFarmerId());
        
        Farmer farmer = farmerMapper.selectById(dto.getFarmerId());
        if (farmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        
        AssistanceHistory history = new AssistanceHistory();
        BeanUtil.copyProperties(dto, history);
        history.setFarmerName(farmer.getName());
        history.setFarmerIdCard(farmer.getIdCard());
        history.setStatus(1);
        if (history.getAssistanceAmount() == null) {
            history.setAssistanceAmount(BigDecimal.ZERO);
        }
        
        assistanceHistoryMapper.insert(history);
        log.info("帮扶历史记录创建成功: id={}, farmerName={}", history.getId(), history.getFarmerName());
        return history.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateHistory(AssistanceHistoryDTO dto) {
        log.info("更新帮扶历史记录: id={}", dto.getId());
        
        AssistanceHistory existHistory = assistanceHistoryMapper.selectById(dto.getId());
        if (existHistory == null) {
            throw new BusinessException("帮扶历史记录不存在");
        }
        
        AssistanceHistory history = new AssistanceHistory();
        BeanUtil.copyProperties(dto, history);
        history.setId(dto.getId());
        
        assistanceHistoryMapper.updateById(history);
        log.info("帮扶历史记录更新成功: id={}", history.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteHistory(Long id) {
        log.info("删除帮扶历史记录: id={}", id);
        
        AssistanceHistory existHistory = assistanceHistoryMapper.selectById(id);
        if (existHistory == null) {
            throw new BusinessException("帮扶历史记录不存在");
        }
        
        assistanceHistoryMapper.deleteById(id);
        log.info("帮扶历史记录删除成功: id={}", id);
    }

    public BigDecimal getTotalAssistanceAmount(Long farmerId) {
        List<AssistanceHistory> histories = assistanceHistoryMapper.selectList(
                new LambdaQueryWrapper<AssistanceHistory>()
                        .eq(AssistanceHistory::getFarmerId, farmerId)
                        .eq(AssistanceHistory::getStatus, 1)
        );
        
        return histories.stream()
                .map(h -> h.getAssistanceAmount() != null ? h.getAssistanceAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getAssistanceCount(Long farmerId) {
        return assistanceHistoryMapper.selectCount(
                new LambdaQueryWrapper<AssistanceHistory>()
                        .eq(AssistanceHistory::getFarmerId, farmerId)
                        .eq(AssistanceHistory::getStatus, 1)
        );
    }
}
