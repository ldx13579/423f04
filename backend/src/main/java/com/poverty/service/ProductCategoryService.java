package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.ProductCategoryDTO;
import com.poverty.entity.ProductCategory;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.ProductCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
public class ProductCategoryService {

    @Autowired
    private ProductCategoryMapper categoryMapper;

    public List<ProductCategory> getAllCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getSort)
        );
    }

    public List<ProductCategory> getParentCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getParentId, 0)
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getSort)
        );
    }

    public List<ProductCategory> getChildCategories(Long parentId) {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getParentId, parentId)
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getSort)
        );
    }

    public PageResult<ProductCategory> getCategoryPage(Long current, Long size, String name, Long parentId, Integer status) {
        Page<ProductCategory> page = new Page<>(current, size);
        
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), ProductCategory::getName, name)
               .eq(parentId != null, ProductCategory::getParentId, parentId)
               .eq(status != null, ProductCategory::getStatus, status)
               .orderByAsc(ProductCategory::getSort);
        
        Page<ProductCategory> result = categoryMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    public ProductCategory getCategoryById(Long id) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(ProductCategoryDTO dto) {
        log.info("创建产品分类: name={}", dto.getName());
        
        ProductCategory category = new ProductCategory();
        BeanUtil.copyProperties(dto, category);
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        
        categoryMapper.insert(category);
        log.info("产品分类创建成功: id={}", category.getId());
        return category.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(ProductCategoryDTO dto) {
        log.info("更新产品分类: id={}", dto.getId());
        
        ProductCategory existCategory = categoryMapper.selectById(dto.getId());
        if (existCategory == null) {
            throw new BusinessException("分类不存在");
        }
        
        ProductCategory category = new ProductCategory();
        BeanUtil.copyProperties(dto, category);
        category.setId(dto.getId());
        
        categoryMapper.updateById(category);
        log.info("产品分类更新成功: id={}", category.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        log.info("删除产品分类: id={}", id);
        
        ProductCategory existCategory = categoryMapper.selectById(id);
        if (existCategory == null) {
            throw new BusinessException("分类不存在");
        }
        
        List<ProductCategory> children = getChildCategories(id);
        if (!children.isEmpty()) {
            throw new BusinessException("该分类下存在子分类，无法删除");
        }
        
        categoryMapper.deleteById(id);
        log.info("产品分类删除成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新产品分类状态: id={}, status={}", id, status);
        
        ProductCategory existCategory = categoryMapper.selectById(id);
        if (existCategory == null) {
            throw new BusinessException("分类不存在");
        }
        
        ProductCategory category = new ProductCategory();
        category.setId(id);
        category.setStatus(status);
        
        categoryMapper.updateById(category);
        log.info("产品分类状态更新成功: id={}", id);
    }
}
