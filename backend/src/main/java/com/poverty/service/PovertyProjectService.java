package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.PovertyProjectDTO;
import com.poverty.entity.PovertyProject;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.PovertyProjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PovertyProjectService {

    @Autowired
    private PovertyProjectMapper projectMapper;

    public PageResult<PovertyProject> getProjectPage(Long current, Long size, String projectName, 
            String projectType, String status, String responsibleDepartment) {
        Page<PovertyProject> page = new Page<>(current, size);
        
        LambdaQueryWrapper<PovertyProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(projectName), PovertyProject::getProjectName, projectName)
               .eq(StringUtils.hasText(projectType), PovertyProject::getProjectType, projectType)
               .eq(StringUtils.hasText(status), PovertyProject::getStatus, status)
               .like(StringUtils.hasText(responsibleDepartment), PovertyProject::getResponsibleDepartment, responsibleDepartment)
               .orderByDesc(PovertyProject::getCreateTime);
        
        Page<PovertyProject> result = projectMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public PovertyProject getProjectById(Long id) {
        PovertyProject project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        return project;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createProject(PovertyProjectDTO dto) {
        log.info("创建扶贫项目: projectName={}", dto.getProjectName());
        
        PovertyProject project = new PovertyProject();
        BeanUtil.copyProperties(dto, project);
        
        if (!StringUtils.hasText(project.getProjectCode())) {
            project.setProjectCode("PJ" + IdUtil.getSnowflakeNextIdStr());
        }
        
        project.setAllocatedAmount(BigDecimal.ZERO);
        project.setUsedAmount(BigDecimal.ZERO);
        project.setProgress(0);
        project.setBenefitedFarmers(dto.getBenefitedFarmers() != null ? dto.getBenefitedFarmers() : 0);
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : "DRAFT");
        
        projectMapper.insert(project);
        log.info("扶贫项目创建成功: id={}", project.getId());
        return project.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProject(PovertyProjectDTO dto) {
        log.info("更新扶贫项目: id={}", dto.getId());
        
        PovertyProject existProject = projectMapper.selectById(dto.getId());
        if (existProject == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        PovertyProject project = new PovertyProject();
        BeanUtil.copyProperties(dto, project);
        project.setId(dto.getId());
        
        projectMapper.updateById(project);
        log.info("扶贫项目更新成功: id={}", project.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id) {
        log.info("删除扶贫项目: id={}", id);
        
        PovertyProject existProject = projectMapper.selectById(id);
        if (existProject == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        if (!"DRAFT".equals(existProject.getStatus()) && !"CANCELLED".equals(existProject.getStatus())) {
            throw new BusinessException("项目已立项，无法删除");
        }
        
        projectMapper.deleteById(id);
        log.info("扶贫项目删除成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        log.info("更新项目状态: id={}, status={}", id, status);
        
        PovertyProject existProject = projectMapper.selectById(id);
        if (existProject == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        PovertyProject project = new PovertyProject();
        project.setId(id);
        project.setStatus(status);
        
        projectMapper.updateById(project);
        log.info("项目状态更新成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long id, Integer progress) {
        log.info("更新项目进度: id={}, progress={}", id, progress);
        
        PovertyProject existProject = projectMapper.selectById(id);
        if (existProject == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        if (progress < 0 || progress > 100) {
            throw new BusinessException("进度值必须在0-100之间");
        }
        
        PovertyProject project = new PovertyProject();
        project.setId(id);
        project.setProgress(progress);
        
        if (progress == 100) {
            project.setStatus("COMPLETED");
        }
        
        projectMapper.updateById(project);
        log.info("项目进度更新成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addAllocatedAmount(Long projectId, BigDecimal amount) {
        projectMapper.update(null,
                new LambdaUpdateWrapper<PovertyProject>()
                        .eq(PovertyProject::getId, projectId)
                        .setSql("allocated_amount = allocated_amount + " + amount)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUsedAmount(Long projectId, BigDecimal amount) {
        projectMapper.update(null,
                new LambdaUpdateWrapper<PovertyProject>()
                        .eq(PovertyProject::getId, projectId)
                        .setSql("used_amount = used_amount + " + amount)
        );
    }

    public Map<String, Object> getProjectStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalCount", projectMapper.selectCount(null));
        
        stats.put("draftCount", projectMapper.selectCount(
                new LambdaQueryWrapper<PovertyProject>().eq(PovertyProject::getStatus, "DRAFT")
        ));
        
        stats.put("approvedCount", projectMapper.selectCount(
                new LambdaQueryWrapper<PovertyProject>().eq(PovertyProject::getStatus, "APPROVED")
        ));
        
        stats.put("inProgressCount", projectMapper.selectCount(
                new LambdaQueryWrapper<PovertyProject>().eq(PovertyProject::getStatus, "IN_PROGRESS")
        ));
        
        stats.put("completedCount", projectMapper.selectCount(
                new LambdaQueryWrapper<PovertyProject>().eq(PovertyProject::getStatus, "COMPLETED")
        ));
        
        return stats;
    }

    public List<PovertyProject> getProjectsByType(String projectType) {
        return projectMapper.selectList(
                new LambdaQueryWrapper<PovertyProject>()
                        .eq(PovertyProject::getProjectType, projectType)
                        .orderByDesc(PovertyProject::getCreateTime)
        );
    }
}
