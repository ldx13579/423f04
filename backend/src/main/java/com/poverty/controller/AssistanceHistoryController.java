package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.AssistanceHistoryDTO;
import com.poverty.entity.AssistanceHistory;
import com.poverty.service.AssistanceHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "帮扶历史管理接口")
@RestController
@RequestMapping("/api/assistance")
public class AssistanceHistoryController {

    @Autowired
    private AssistanceHistoryService assistanceHistoryService;

    @ApiOperation("分页查询帮扶历史列表")
    @GetMapping("/page")
    public Result<PageResult<AssistanceHistory>> getHistoryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("农户ID") @RequestParam(required = false) Long farmerId,
            @ApiParam("帮扶类型") @RequestParam(required = false) String assistanceType,
            @ApiParam("帮扶单位") @RequestParam(required = false) String assistanceUnit) {
        PageResult<AssistanceHistory> result = assistanceHistoryService.getHistoryPage(
                current, size, farmerId, assistanceType, assistanceUnit);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询帮扶历史详情")
    @GetMapping("/{id}")
    public Result<AssistanceHistory> getHistoryById(@PathVariable Long id) {
        AssistanceHistory history = assistanceHistoryService.getHistoryById(id);
        return Result.success(history);
    }

    @ApiOperation("根据农户ID查询帮扶历史列表")
    @GetMapping("/farmer/{farmerId}")
    public Result<List<AssistanceHistory>> getHistoryByFarmerId(@PathVariable Long farmerId) {
        List<AssistanceHistory> histories = assistanceHistoryService.getHistoryByFarmerId(farmerId);
        return Result.success(histories);
    }

    @ApiOperation("新增帮扶历史记录")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createHistory(@Valid @RequestBody AssistanceHistoryDTO dto) {
        Long id = assistanceHistoryService.createHistory(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新帮扶历史记录")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateHistory(@Valid @RequestBody AssistanceHistoryDTO dto) {
        assistanceHistoryService.updateHistory(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除帮扶历史记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteHistory(@PathVariable Long id) {
        assistanceHistoryService.deleteHistory(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("获取农户帮扶统计信息")
    @GetMapping("/stats/{farmerId}")
    public Result<Map<String, Object>> getFarmerAssistanceStats(@PathVariable Long farmerId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAmount", assistanceHistoryService.getTotalAssistanceAmount(farmerId));
        stats.put("assistanceCount", assistanceHistoryService.getAssistanceCount(farmerId));
        return Result.success(stats);
    }
}
