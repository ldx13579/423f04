package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.FundAllocationDTO;
import com.poverty.entity.FundAllocation;
import com.poverty.service.FundAllocationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@Api(tags = "资金拨付管理接口")
@RestController
@RequestMapping("/api/fund/allocation")
public class FundAllocationController {

    @Autowired
    private FundAllocationService allocationService;

    @ApiOperation("分页查询资金拨付记录")
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<FundAllocation>> getPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("项目ID") @RequestParam(required = false) Long projectId,
            @ApiParam("审批状态") @RequestParam(required = false) String approvalStatus,
            @ApiParam("拨付单号") @RequestParam(required = false) String allocationNo) {
        PageResult<FundAllocation> result = allocationService.getPage(
                current, size, projectId, approvalStatus, allocationNo);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询资金拨付详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FundAllocation> getById(@PathVariable Long id) {
        FundAllocation allocation = allocationService.getById(id);
        return Result.success(allocation);
    }

    @ApiOperation("根据项目ID查询资金拨付列表")
    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<FundAllocation>> getByProjectId(@PathVariable Long projectId) {
        List<FundAllocation> allocations = allocationService.getByProjectId(projectId);
        return Result.success(allocations);
    }

    @ApiOperation("新增资金拨付记录")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> create(@Valid @RequestBody FundAllocationDTO dto) {
        Long id = allocationService.create(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新资金拨付记录")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody FundAllocationDTO dto) {
        allocationService.update(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除资金拨付记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        allocationService.delete(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("审批资金拨付记录")
    @PostMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approve(
            @PathVariable Long id,
            @RequestParam String approver,
            @RequestParam(required = false) String approvalComment,
            @RequestParam Boolean isApproved) {
        allocationService.approve(id, approver, approvalComment, isApproved);
        return Result.success(isApproved ? "审批通过" : "审批拒绝", null);
    }

    @ApiOperation("获取项目已拨付总金额")
    @GetMapping("/total/{projectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<BigDecimal> getTotalAllocatedByProject(@PathVariable Long projectId) {
        BigDecimal total = allocationService.getTotalAllocatedByProject(projectId);
        return Result.success(total);
    }
}
