package com.poverty.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.poverty.common.ErrorCode;
import com.poverty.dto.CartDTO;
import com.poverty.entity.Cart;
import com.poverty.entity.Product;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.CartMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductService productService;

    public List<Cart> getCartList(Long userId) {
        return cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getStatus, 1)
                        .orderByDesc(Cart::getCreateTime)
        );
    }

    public List<Cart> getSelectedCartList(Long userId) {
        return cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getSelected, 1)
                        .eq(Cart::getStatus, 1)
                        .orderByDesc(Cart::getCreateTime)
        );
    }

    public Cart getCartByUserAndProduct(Long userId, Long productId) {
        return cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getProductId, productId)
                        .eq(Cart::getStatus, 1)
        );
    }

    public Cart getCartByUserProductSpec(Long userId, Long productId, String specifications) {
        return cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getProductId, productId)
                        .eq(Cart::getSpecifications, specifications)
                        .eq(Cart::getStatus, 1)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Long addToCart(Long userId, Long productId, String specifications, Integer quantity) {
        log.info("添加购物车: userId={}, productId={}, specifications={}, quantity={}", userId, productId, specifications, quantity);
        
        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        
        if (product.getStatus() != 1 || !"APPROVED".equals(product.getAuditStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE);
        }
        
        if (product.getStock() < quantity) {
            throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
        }
        
        Cart existCart = getCartByUserProductSpec(userId, productId, specifications);
        if (existCart != null) {
            int newQuantity = existCart.getQuantity() + quantity;
            if (newQuantity > product.getStock()) {
                throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
            }
            
            Cart cart = new Cart();
            cart.setId(existCart.getId());
            cart.setQuantity(newQuantity);
            cartMapper.updateById(cart);
            
            log.info("购物车数量更新: id={}, quantity={}", existCart.getId(), newQuantity);
            return existCart.getId();
        }
        
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setSpecifications(specifications);
        cart.setQuantity(quantity);
        cart.setSelected(1);
        cart.setStatus(1);
        
        cartMapper.insert(cart);
        log.info("购物车添加成功: id={}, specifications={}", cart.getId(), specifications);
        return cart.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        log.info("更新购物车数量: userId={}, cartId={}, quantity={}", userId, cartId, quantity);
        
        Cart existCart = cartMapper.selectById(cartId);
        if (existCart == null || !existCart.getUserId().equals(userId)) {
            throw new BusinessException("购物车记录不存在");
        }
        
        Product product = productService.getProductById(existCart.getProductId());
        if (product != null && product.getStock() < quantity) {
            throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
        }
        
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
        
        log.info("购物车数量更新成功: id={}", cartId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateSelected(Long userId, Long cartId, Integer selected) {
        log.info("更新购物车选中状态: userId={}, cartId={}, selected={}", userId, cartId, selected);
        
        Cart existCart = cartMapper.selectById(cartId);
        if (existCart == null || !existCart.getUserId().equals(userId)) {
            throw new BusinessException("购物车记录不存在");
        }
        
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setSelected(selected);
        cartMapper.updateById(cart);
        
        log.info("购物车选中状态更新成功: id={}", cartId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAllSelected(Long userId, Integer selected) {
        log.info("更新所有购物车选中状态: userId={}, selected={}", userId, selected);
        
        cartMapper.update(null,
                new LambdaUpdateWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .set(Cart::getSelected, selected)
        );
        
        log.info("所有购物车选中状态更新成功");
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long userId, List<Long> cartIds) {
        log.info("删除购物车: userId={}, cartIds={}", userId, cartIds);
        
        for (Long cartId : cartIds) {
            Cart existCart = cartMapper.selectById(cartId);
            if (existCart != null && existCart.getUserId().equals(userId)) {
                cartMapper.deleteById(cartId);
            }
        }
        
        log.info("购物车删除成功");
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearSelectedCart(Long userId) {
        log.info("清空已选中购物车: userId={}", userId);
        
        cartMapper.delete(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getSelected, 1)
        );
        
        log.info("已选中购物车清空成功");
    }

    public int getCartCount(Long userId) {
        return cartMapper.selectCount(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getStatus, 1)
        ).intValue();
    }

    public Map<String, Object> getCartSummary(Long userId) {
        List<Cart> cartList = getSelectedCartList(userId);
        Map<String, Object> summary = new HashMap<>();
        
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Map<String, Object>> items = new ArrayList<>();
        
        for (Cart cart : cartList) {
            try {
                Product product = productService.getProductById(cart.getProductId());
                if (product != null && product.getStatus() == 1 && "APPROVED".equals(product.getAuditStatus())) {
                    BigDecimal itemAmount = product.getPrice().multiply(new BigDecimal(cart.getQuantity()));
                    totalQuantity += cart.getQuantity();
                    totalAmount = totalAmount.add(itemAmount);
                    
                    Map<String, Object> item = new HashMap<>();
                    item.put("cartId", cart.getId());
                    item.put("productId", product.getId());
                    item.put("productName", product.getName());
                    item.put("coverImage", product.getCoverImage());
                    item.put("price", product.getPrice());
                    item.put("quantity", cart.getQuantity());
                    item.put("unit", product.getUnit());
                    item.put("origin", product.getOrigin());
                    item.put("farmerId", product.getFarmerId());
                    items.add(item);
                }
            } catch (Exception e) {
                log.error("获取商品信息失败: productId={}", cart.getProductId(), e);
            }
        }
        
        summary.put("totalQuantity", totalQuantity);
        summary.put("totalAmount", totalAmount);
        summary.put("items", items);
        
        return summary;
    }
}
