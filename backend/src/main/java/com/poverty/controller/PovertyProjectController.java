package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.PovertyProjectDTO;
import com.poverty.entity.PovertyProject;
import com.poverty.service.PovertyProjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Api(tags = "扶贫项目管理接口")
@RestController
@RequestMapping("/api/project")
public class PovertyProjectController {

    @Autowired
    private PovertyProjectService projectService;

    @ApiOperation("分页查询项目列表")
    @GetMapping("/page")
    public Result<PageResult<PovertyProject>> getProjectPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("项目名称") @RequestParam(required = false) String projectName,
            @ApiParam("项目类型") @RequestParam(required = false) String projectType,
            @ApiParam("项目状态") @RequestParam(required = false) String status,
            @ApiParam("责任部门") @RequestParam(required = false) String responsibleDepartment) {
        PageResult<PovertyProject> result = projectService.getProjectPage(
                current, size, projectName, projectType, status, responsibleDepartment);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询项目详情")
    @GetMapping("/{id}")
    public Result<PovertyProject> getProjectById(@PathVariable Long id) {
        PovertyProject project = projectService.getProjectById(id);
        return Result.success(project);
    }

    @ApiOperation("新增项目")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createProject(@Valid @RequestBody PovertyProjectDTO dto) {
        Long id = projectService.createProject(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新项目")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateProject(@Valid @RequestBody PovertyProjectDTO dto) {
        projectService.updateProject(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除项目")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("更新项目状态")
    @PutMapping("/status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        projectService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @ApiOperation("更新项目进度")
    @PutMapping("/progress/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateProgress(@PathVariable Long id, @RequestParam Integer progress) {
        projectService.updateProgress(id, progress);
        return Result.success("进度更新成功", null);
    }

    @ApiOperation("获取项目统计信息")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getProjectStats() {
        Map<String, Object> stats = projectService.getProjectStats();
        return Result.success(stats);
    }

    @ApiOperation("根据类型查询项目列表")
    @GetMapping("/type/{projectType}")
    public Result<List<PovertyProject>> getProjectsByType(@PathVariable String projectType) {
        List<PovertyProject> projects = projectService.getProjectsByType(projectType);
        return Result.success(projects);
    }

    @ApiOperation("项目立项")
    @PostMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approveProject(@PathVariable Long id) {
        projectService.updateStatus(id, "APPROVED");
        return Result.success("项目立项成功", null);
    }

    @ApiOperation("启动项目")
    @PostMapping("/start/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> startProject(@PathVariable Long id) {
        projectService.updateStatus(id, "IN_PROGRESS");
        return Result.success("项目启动成功", null);
    }

    @ApiOperation("完成项目")
    @PostMapping("/complete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> completeProject(@PathVariable Long id) {
        projectService.updateStatus(id, "COMPLETED");
        projectService.updateProgress(id, 100);
        return Result.success("项目完成", null);
    }

    @ApiOperation("取消项目")
    @PostMapping("/cancel/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancelProject(@PathVariable Long id) {
        projectService.updateStatus(id, "CANCELLED");
        return Result.success("项目已取消", null);
    }
}
