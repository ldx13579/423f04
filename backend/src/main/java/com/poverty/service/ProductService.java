package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.ProductDTO;
import com.poverty.entity.Product;
import com.poverty.entity.Farmer;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.ProductMapper;
import com.poverty.mapper.FarmerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private FarmerMapper farmerMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PageResult<Product> getProductPage(Long current, Long size, String name, Long categoryId, 
            Long farmerId, Integer status, String auditStatus, Boolean isRecommended, String sortField, Boolean isAsc) {
        Page<Product> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Product::getName, name)
               .eq(categoryId != null, Product::getCategoryId, categoryId)
               .eq(farmerId != null, Product::getFarmerId, farmerId)
               .eq(status != null, Product::getStatus, status)
               .eq(StringUtils.hasText(auditStatus), Product::getAuditStatus, auditStatus)
               .eq(isRecommended != null, Product::getIsRecommended, isRecommended ? 1 : 0);
        
        if (StringUtils.hasText(sortField)) {
            if (Boolean.TRUE.equals(isAsc)) {
                wrapper.orderByAsc(getSortField(sortField));
            } else {
                wrapper.orderByDesc(getSortField(sortField));
            }
        } else {
            wrapper.orderByDesc(Product::getCreateTime);
        }
        
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    private com.baomidou.mybatisplus.core.toolkit.support.SFunction<Product, ?> getSortField(String field) {
        switch (field) {
            case "price":
                return Product::getPrice;
            case "salesCount":
                return Product::getSalesCount;
            case "viewCount":
                return Product::getViewCount;
            case "createTime":
            default:
                return Product::getCreateTime;
        }
    }

    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        productMapper.update(null,
                new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, id)
                        .setSql("view_count = view_count + 1")
        );
        
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createProduct(ProductDTO dto) {
        log.info("创建农产品: name={}, farmerId={}", dto.getName(), dto.getFarmerId());
        
        Farmer farmer = farmerMapper.selectById(dto.getFarmerId());
        if (farmer == null) {
            throw new BusinessException(ErrorCode.FARMER_NOT_FOUND);
        }
        
        Product product = new Product();
        BeanUtil.copyProperties(dto, product);
        
        if (CollUtil.isNotEmpty(dto.getImageList())) {
            try {
                product.setImages(objectMapper.writeValueAsString(dto.getImageList()));
            } catch (Exception e) {
                log.error("图片列表序列化失败", e);
            }
        }
        
        product.setViewCount(0);
        product.setSalesCount(0);
        product.setStatus(0);
        product.setAuditStatus("PENDING");
        product.setIsQualified(dto.getIsQualified() != null ? dto.getIsQualified() : 1);
        product.setIsRecommended(dto.getIsRecommended() != null ? dto.getIsRecommended() : 0);
        
        if (dto.getOriginalPrice() == null) {
            product.setOriginalPrice(dto.getPrice());
        }
        if (dto.getStock() == null) {
            product.setStock(0);
        }
        if (!StringUtils.hasText(dto.getUnit())) {
            product.setUnit("斤");
        }
        
        productMapper.insert(product);
        log.info("农产品创建成功: id={}", product.getId());
        return product.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProduct(ProductDTO dto) {
        log.info("更新农产品: id={}", dto.getId());
        
        Product existProduct = productMapper.selectById(dto.getId());
        if (existProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        Product product = new Product();
        BeanUtil.copyProperties(dto, product);
        product.setId(dto.getId());
        
        if (CollUtil.isNotEmpty(dto.getImageList())) {
            try {
                product.setImages(objectMapper.writeValueAsString(dto.getImageList()));
            } catch (Exception e) {
                log.error("图片列表序列化失败", e);
            }
        }
        
        productMapper.updateById(product);
        log.info("农产品更新成功: id={}", product.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long id) {
        log.info("删除农产品: id={}", id);
        
        Product existProduct = productMapper.selectById(id);
        if (existProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        productMapper.deleteById(id);
        log.info("农产品删除成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新农产品状态: id={}, status={}", id, status);
        
        Product existProduct = productMapper.selectById(id);
        if (existProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        if (status == 1 && !"APPROVED".equals(existProduct.getAuditStatus())) {
            throw new BusinessException("产品未通过审核，无法上架");
        }
        
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        
        productMapper.updateById(product);
        log.info("农产品状态更新成功: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditProduct(Long id, String auditStatus, String auditComment) {
        log.info("审核农产品: id={}, auditStatus={}", id, auditStatus);
        
        Product existProduct = productMapper.selectById(id);
        if (existProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        Product product = new Product();
        product.setId(id);
        product.setAuditStatus(auditStatus);
        product.setAuditComment(auditComment);
        
        productMapper.updateById(product);
        log.info("农产品审核完成: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStock(Long id, Integer stock) {
        log.info("更新农产品库存: id={}, stock={}", id, stock);
        
        Product existProduct = productMapper.selectById(id);
        if (existProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        if (stock < 0) {
            throw new BusinessException("库存数量不能为负数");
        }
        
        Product product = new Product();
        product.setId(id);
        product.setStock(stock);
        
        productMapper.updateById(product);
        log.info("农产品库存更新成功: id={}", id);
    }

    public List<Product> getRecommendProducts(Integer limit) {
        return productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsRecommended, 1)
                        .eq(Product::getStatus, 1)
                        .eq(Product::getAuditStatus, "APPROVED")
                        .orderByDesc(Product::getSalesCount)
                        .last("LIMIT " + (limit != null ? limit : 10))
        );
    }

    public List<Product> getHotProducts(Integer limit) {
        return productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .eq(Product::getAuditStatus, "APPROVED")
                        .orderByDesc(Product::getSalesCount)
                        .last("LIMIT " + (limit != null ? limit : 10))
        );
    }

    public List<Product> getNewProducts(Integer limit) {
        return productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .eq(Product::getAuditStatus, "APPROVED")
                        .orderByDesc(Product::getCreateTime)
                        .last("LIMIT " + (limit != null ? limit : 10))
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        if (product.getStock() < quantity) {
            throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
        }
        
        productMapper.update(null,
                new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, productId)
                        .setSql("stock = stock - " + quantity)
                        .setSql("sales_count = sales_count + " + quantity)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(Long productId, Integer quantity) {
        productMapper.update(null,
                new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, productId)
                        .setSql("stock = stock + " + quantity)
                        .setSql("sales_count = sales_count - " + quantity)
        );
    }
}
