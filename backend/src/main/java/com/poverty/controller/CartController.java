package com.poverty.controller;

import com.poverty.common.Result;
import com.poverty.dto.CartDTO;
import com.poverty.entity.Cart;
import com.poverty.security.UserPrincipal;
import com.poverty.service.CartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "购物车管理接口")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @ApiOperation("获取购物车列表")
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<List<Cart>> getCartList(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<Cart> cartList = cartService.getCartList(userPrincipal.getUserId());
        return Result.success(cartList);
    }

    @ApiOperation("获取购物车商品数量")
    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Integer> getCartCount(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        int count = cartService.getCartCount(userPrincipal.getUserId());
        return Result.success(count);
    }

    @ApiOperation("获取购物车结算摘要")
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Map<String, Object>> getCartSummary(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        Map<String, Object> summary = cartService.getCartSummary(userPrincipal.getUserId());
        return Result.success(summary);
    }

    @ApiOperation("添加商品到购物车")
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Long> addToCart(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam Long productId,
            @RequestParam(required = false) String specifications,
            @RequestParam(defaultValue = "1") Integer quantity) {
        Long cartId = cartService.addToCart(userPrincipal.getUserId(), productId, specifications, quantity);
        return Result.success("添加成功", cartId);
    }

    @ApiOperation("更新购物车商品数量")
    @PutMapping("/quantity")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> updateQuantity(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam Long cartId,
            @RequestParam Integer quantity) {
        cartService.updateQuantity(userPrincipal.getUserId(), cartId, quantity);
        return Result.success("更新成功", null);
    }

    @ApiOperation("更新购物车选中状态")
    @PutMapping("/selected")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> updateSelected(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam Long cartId,
            @RequestParam Integer selected) {
        cartService.updateSelected(userPrincipal.getUserId(), cartId, selected);
        return Result.success("更新成功", null);
    }

    @ApiOperation("全选/取消全选")
    @PutMapping("/selected/all")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> updateAllSelected(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam Integer selected) {
        cartService.updateAllSelected(userPrincipal.getUserId(), selected);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除购物车商品")
    @DeleteMapping
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> removeFromCart(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody List<Long> cartIds) {
        cartService.removeFromCart(userPrincipal.getUserId(), cartIds);
        return Result.success("删除成功", null);
    }

    @ApiOperation("清空已选中购物车")
    @DeleteMapping("/clear-selected")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> clearSelectedCart(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        cartService.clearSelectedCart(userPrincipal.getUserId());
        return Result.success("清空成功", null);
    }
}
