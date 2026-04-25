package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.ProjectProgressDTO;
import com.poverty.entity.ProjectProgress;
import com.poverty.service.ProjectProgressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "项目进度管理接口")
@RestController
@RequestMapping("/api/project/progress")
public class ProjectProgressController {

    @Autowired
    private ProjectProgressService progressService;

    @ApiOperation("分页查询项目进度记录")
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ProjectProgress>> getPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("项目ID") @RequestParam(required = false) Long projectId) {
        PageResult<ProjectProgress> result = progressService.getPage(current, size, projectId);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询项目进度详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectProgress> getById(@PathVariable Long id) {
        ProjectProgress progress = progressService.getById(id);
        return Result.success(progress);
    }

    @ApiOperation("根据项目ID查询进度列表")
    @GetMapping("/project/{projectId}")
    public Result<List<ProjectProgress>> getByProjectId(@PathVariable Long projectId) {
        List<ProjectProgress> progresses = progressService.getByProjectId(projectId);
        return Result.success(progresses);
    }

    @ApiOperation("新增项目进度记录")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> create(@Valid @RequestBody ProjectProgressDTO dto) {
        Long id = progressService.create(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新项目进度记录")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody ProjectProgressDTO dto) {
        progressService.update(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除项目进度记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        progressService.delete(id);
        return Result.success("删除成功", null);
    }
}
