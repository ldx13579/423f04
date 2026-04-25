package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.ProjectProgressDTO;
import com.poverty.entity.PovertyProject;
import com.poverty.entity.ProjectProgress;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.ProjectProgressMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ProjectProgressService {

    @Autowired
    private ProjectProgressMapper progressMapper;

    @Autowired
    private PovertyProjectService projectService;

    public PageResult<ProjectProgress> getPage(Long current, Long size, Long projectId) {
        Page<ProjectProgress> page = new Page<>(current, size);
        
        LambdaQueryWrapper<ProjectProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(projectId != null, ProjectProgress::getProjectId, projectId)
               .eq(ProjectProgress::getStatus, 1)
               .orderByDesc(ProjectProgress::getProgressDate);
        
        Page<ProjectProgress> result = progressMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public ProjectProgress getById(Long id) {
        ProjectProgress progress = progressMapper.selectById(id);
        if (progress == null) {
            throw new BusinessException("项目进度记录不存在");
        }
        return progress;
    }

    public List<ProjectProgress> getByProjectId(Long projectId) {
        return progressMapper.selectList(
                new LambdaQueryWrapper<ProjectProgress>()
                        .eq(ProjectProgress::getProjectId, projectId)
                        .eq(ProjectProgress::getStatus, 1)
                        .orderByDesc(ProjectProgress::getProgressDate)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(ProjectProgressDTO dto) {
        log.info("创建项目进度记录: projectId={}", dto.getProjectId());
        
        PovertyProject project = projectService.getProjectById(dto.getProjectId());
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        ProjectProgress progress = new ProjectProgress();
        BeanUtil.copyProperties(dto, progress);
        progress.setStatus(1);
        
        progressMapper.insert(progress);
        
        projectService.updateProgress(dto.getProjectId(), dto.getProgressValue());
        
        log.info("项目进度记录创建成功: id={}", progress.getId());
        return progress.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(ProjectProgressDTO dto) {
        log.info("更新项目进度记录: id={}", dto.getId());
        
        ProjectProgress existProgress = progressMapper.selectById(dto.getId());
        if (existProgress == null) {
            throw new BusinessException("项目进度记录不存在");
        }
        
        ProjectProgress progress = new ProjectProgress();
        BeanUtil.copyProperties(dto, progress);
        progress.setId(dto.getId());
        
        progressMapper.updateById(progress);
        log.info("项目进度记录更新成功: id={}", progress.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除项目进度记录: id={}", id);
        
        ProjectProgress existProgress = progressMapper.selectById(id);
        if (existProgress == null) {
            throw new BusinessException("项目进度记录不存在");
        }
        
        progressMapper.deleteById(id);
        log.info("项目进度记录删除成功: id={}", id);
    }
}
