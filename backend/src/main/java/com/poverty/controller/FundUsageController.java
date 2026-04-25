package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.FundUsageDTO;
import com.poverty.entity.FundUsage;
import com.poverty.service.FundUsageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@Api(tags = "资金使用管理接口")
@RestController
@RequestMapping("/api/fund/usage")
public class FundUsageController {

    @Autowired
    private FundUsageService usageService;

    @ApiOperation("分页查询资金使用记录")
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<FundUsage>> getPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("项目ID") @RequestParam(required = false) Long projectId,
            @ApiParam("拨付记录ID") @RequestParam(required = false) Long allocationId) {
        PageResult<FundUsage> result = usageService.getPage(current, size, projectId, allocationId);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询资金使用详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FundUsage> getById(@PathVariable Long id) {
        FundUsage usage = usageService.getById(id);
        return Result.success(usage);
    }

    @ApiOperation("根据项目ID查询资金使用列表")
    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<FundUsage>> getByProjectId(@PathVariable Long projectId) {
        List<FundUsage> usages = usageService.getByProjectId(projectId);
        return Result.success(usages);
    }

    @ApiOperation("根据拨付记录ID查询资金使用列表")
    @GetMapping("/allocation/{allocationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<FundUsage>> getByAllocationId(@PathVariable Long allocationId) {
        List<FundUsage> usages = usageService.getByAllocationId(allocationId);
        return Result.success(usages);
    }

    @ApiOperation("新增资金使用记录")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> create(@Valid @RequestBody FundUsageDTO dto) {
        Long id = usageService.create(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新资金使用记录")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody FundUsageDTO dto) {
        usageService.update(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除资金使用记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        usageService.delete(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("获取项目已使用总金额")
    @GetMapping("/total/project/{projectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<BigDecimal> getTotalUsedByProject(@PathVariable Long projectId) {
        BigDecimal total = usageService.getTotalUsedByProject(projectId);
        return Result.success(total);
    }

    @ApiOperation("获取拨付记录已使用金额")
    @GetMapping("/total/allocation/{allocationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<BigDecimal> getTotalUsedByAllocation(@PathVariable Long allocationId) {
        BigDecimal total = usageService.getTotalUsedByAllocation(allocationId);
        return Result.success(total);
    }
}
