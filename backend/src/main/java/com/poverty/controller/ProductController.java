package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.ProductDTO;
import com.poverty.entity.Product;
import com.poverty.service.ProductService;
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

@Api(tags = "农产品管理接口")
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @ApiOperation("分页查询农产品列表")
    @GetMapping("/page")
    public Result<PageResult<Product>> getProductPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("产品名称") @RequestParam(required = false) String name,
            @ApiParam("分类ID") @RequestParam(required = false) Long categoryId,
            @ApiParam("农户ID") @RequestParam(required = false) Long farmerId,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            @ApiParam("审核状态") @RequestParam(required = false) String auditStatus,
            @ApiParam("是否推荐") @RequestParam(required = false) Boolean isRecommended,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("是否升序") @RequestParam(required = false) Boolean isAsc) {
        PageResult<Product> result = productService.getProductPage(
                current, size, name, categoryId, farmerId, status, auditStatus, isRecommended, sortField, isAsc);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询农产品详情")
    @GetMapping("/detail/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return Result.success(product);
    }

    @ApiOperation("新增农产品")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Long> createProduct(@Valid @RequestBody ProductDTO dto) {
        Long id = productService.createProduct(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新农产品")
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> updateProduct(@Valid @RequestBody ProductDTO dto) {
        productService.updateProduct(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除农产品")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("上架/下架农产品")
    @PutMapping("/status/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.success(status == 1 ? "上架成功" : "下架成功", null);
    }

    @ApiOperation("审核农产品")
    @PutMapping("/audit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditProduct(
            @PathVariable Long id,
            @RequestParam String auditStatus,
            @RequestParam(required = false) String auditComment) {
        productService.auditProduct(id, auditStatus, auditComment);
        return Result.success("审核成功", null);
    }

    @ApiOperation("更新库存")
    @PutMapping("/stock/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        productService.updateStock(id, stock);
        return Result.success("库存更新成功", null);
    }

    @ApiOperation("获取推荐商品")
    @GetMapping("/recommend")
    public Result<List<Product>> getRecommendProducts(
            @ApiParam("数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getRecommendProducts(limit);
        return Result.success(products);
    }

    @ApiOperation("获取热销商品")
    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(
            @ApiParam("数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getHotProducts(limit);
        return Result.success(products);
    }

    @ApiOperation("获取新品上市")
    @GetMapping("/new")
    public Result<List<Product>> getNewProducts(
            @ApiParam("数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getNewProducts(limit);
        return Result.success(products);
    }

    @ApiOperation("批量上架")
    @PostMapping("/batch/on-sale")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> batchOnSale(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            productService.updateStatus(id, 1);
        }
        return Result.success("批量上架成功", null);
    }

    @ApiOperation("批量下架")
    @PostMapping("/batch/off-sale")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> batchOffSale(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            productService.updateStatus(id, 0);
        }
        return Result.success("批量下架成功", null);
    }
}
