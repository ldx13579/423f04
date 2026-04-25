package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.FarmerDTO;
import com.poverty.entity.Farmer;
import com.poverty.service.FarmerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "农户信息管理接口")
@RestController
@RequestMapping("/api/farmer")
public class FarmerController {

    @Autowired
    private FarmerService farmerService;

    @ApiOperation("分页查询农户列表")
    @GetMapping("/page")
    public Result<PageResult<Farmer>> getFarmerPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("姓名") @RequestParam(required = false) String realName,
            @ApiParam("村庄") @RequestParam(required = false) String village,
            @ApiParam("贫困等级") @RequestParam(required = false) String povertyLevel,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        PageResult<Farmer> result = farmerService.getFarmerPage(current, size, realName, village, povertyLevel, status);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询农户详情")
    @GetMapping("/{id}")
    public Result<Farmer> getFarmerById(@PathVariable Long id) {
        Farmer farmer = farmerService.getFarmerById(id);
        return Result.success(farmer);
    }

    @ApiOperation("新增农户信息")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Long> createFarmer(@Valid @RequestBody FarmerDTO farmerDTO) {
        Long id = farmerService.createFarmer(farmerDTO);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新农户信息")
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> updateFarmer(@Valid @RequestBody FarmerDTO farmerDTO) {
        farmerService.updateFarmer(farmerDTO);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除农户信息")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteFarmer(@PathVariable Long id) {
        farmerService.deleteFarmer(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("更新农户状态")
    @PutMapping("/status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        farmerService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @ApiOperation("根据贫困等级查询农户列表")
    @GetMapping("/level/{povertyLevel}")
    public Result<List<Farmer>> getFarmersByPovertyLevel(@PathVariable String povertyLevel) {
        List<Farmer> farmers = farmerService.getFarmersByPovertyLevel(povertyLevel);
        return Result.success(farmers);
    }

    @ApiOperation("获取农户统计信息")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getFarmerStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", farmerService.getFarmerCount());
        stats.put("generalCount", farmerService.getFarmerCountByPovertyLevel("GENERAL"));
        stats.put("mediumCount", farmerService.getFarmerCountByPovertyLevel("MEDIUM"));
        stats.put("severeCount", farmerService.getFarmerCountByPovertyLevel("SEVERE"));
        return Result.success(stats);
    }
}
