package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.ProductCategoryDTO;
import com.poverty.entity.ProductCategory;
import com.poverty.service.ProductCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "产品分类管理接口")
@RestController
@RequestMapping("/api/product/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService categoryService;

    @ApiOperation("获取所有分类")
    @GetMapping("/all")
    public Result<List<ProductCategory>> getAllCategories() {
        List<ProductCategory> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    @ApiOperation("获取父级分类")
    @GetMapping("/parent")
    public Result<List<ProductCategory>> getParentCategories() {
        List<ProductCategory> categories = categoryService.getParentCategories();
        return Result.success(categories);
    }

    @ApiOperation("获取子级分类")
    @GetMapping("/children/{parentId}")
    public Result<List<ProductCategory>> getChildCategories(@PathVariable Long parentId) {
        List<ProductCategory> categories = categoryService.getChildCategories(parentId);
        return Result.success(categories);
    }

    @ApiOperation("分页查询分类列表")
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ProductCategory>> getCategoryPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("分类名称") @RequestParam(required = false) String name,
            @ApiParam("父分类ID") @RequestParam(required = false) Long parentId,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        PageResult<ProductCategory> result = categoryService.getCategoryPage(current, size, name, parentId, status);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询分类详情")
    @GetMapping("/{id}")
    public Result<ProductCategory> getCategoryById(@PathVariable Long id) {
        ProductCategory category = categoryService.getCategoryById(id);
        return Result.success(category);
    }

    @ApiOperation("新增分类")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createCategory(@Valid @RequestBody ProductCategoryDTO dto) {
        Long id = categoryService.createCategory(dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新分类")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateCategory(@Valid @RequestBody ProductCategoryDTO dto) {
        categoryService.updateCategory(dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("更新分类状态")
    @PutMapping("/status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        categoryService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
