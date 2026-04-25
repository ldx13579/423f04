package com.poverty.controller;

import com.poverty.common.PageResult;
import com.poverty.common.Result;
import com.poverty.dto.CreateOrderDTO;
import com.poverty.entity.OrderItem;
import com.poverty.entity.OrderStatusLog;
import com.poverty.entity.Orders;
import com.poverty.security.UserPrincipal;
import com.poverty.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "订单管理接口")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @ApiOperation("分页查询订单列表")
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE', 'FARMER', 'ADMIN')")
    public Result<PageResult<Orders>> getOrderPage(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("订单状态") @RequestParam(required = false) String orderStatus,
            @ApiParam("订单号") @RequestParam(required = false) String orderNo,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("是否升序") @RequestParam(required = false) Boolean isAsc) {
        
        Long userId = "ADMIN".equals(userPrincipal.getRole()) ? null : userPrincipal.getUserId();
        Long farmerId = "FARMER".equals(userPrincipal.getRole()) ? userPrincipal.getUserId() : null;
        
        PageResult<Orders> result = orderService.getOrderPage(
                current, size, userId, farmerId, orderStatus, orderNo, sortField, isAsc);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询订单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE', 'FARMER', 'ADMIN')")
    public Result<Map<String, Object>> getOrderDetail(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Map<String, Object> detail = orderService.getOrderDetail(id, userPrincipal.getUserId());
        return Result.success(detail);
    }

    @ApiOperation("根据订单号查询订单")
    @GetMapping("/no/{orderNo}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE', 'ADMIN')")
    public Result<Orders> getOrderByNo(@PathVariable String orderNo) {
        Orders order = orderService.getOrderByNo(orderNo);
        return Result.success(order);
    }

    @ApiOperation("获取订单商品列表")
    @GetMapping("/items/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE', 'FARMER', 'ADMIN')")
    public Result<List<OrderItem>> getOrderItems(@PathVariable Long orderId) {
        List<OrderItem> items = orderService.getOrderItems(orderId);
        return Result.success(items);
    }

    @ApiOperation("获取订单状态日志")
    @GetMapping("/logs/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE', 'FARMER', 'ADMIN')")
    public Result<List<OrderStatusLog>> getOrderStatusLogs(@PathVariable Long orderId) {
        List<OrderStatusLog> logs = orderService.getOrderStatusLogs(orderId);
        return Result.success(logs);
    }

    @ApiOperation("创建订单")
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<String> createOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreateOrderDTO dto) {
        String orderNo = orderService.createOrder(userPrincipal.getUserId(), userPrincipal.getRole(), dto);
        return Result.success("订单创建成功", orderNo);
    }

    @ApiOperation("支付订单")
    @PostMapping("/pay/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> payOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId,
            @RequestParam String payType) {
        orderService.payOrder(userPrincipal.getUserId(), orderId, payType);
        return Result.success("支付成功", null);
    }

    @ApiOperation("发货")
    @PostMapping("/ship/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public Result<Void> shipOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId,
            @RequestParam String logisticsCompany,
            @RequestParam String logisticsNo) {
        orderService.shipOrder(orderId, logisticsCompany, logisticsNo, userPrincipal.getUserId(), userPrincipal.getUsername());
        return Result.success("发货成功", null);
    }

    @ApiOperation("确认收货")
    @PostMapping("/receive/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> confirmReceive(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId) {
        orderService.confirmReceive(userPrincipal.getUserId(), orderId);
        return Result.success("确认收货成功", null);
    }

    @ApiOperation("取消订单")
    @PostMapping("/cancel/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> cancelOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId,
            @RequestParam String cancelReason) {
        orderService.cancelOrder(userPrincipal.getUserId(), orderId, cancelReason);
        return Result.success("取消成功", null);
    }

    @ApiOperation("申请退款")
    @PostMapping("/refund/apply/{orderId}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> applyRefund(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId,
            @RequestParam String reason) {
        orderService.applyRefund(userPrincipal.getUserId(), orderId, reason);
        return Result.success("申请成功", null);
    }

    @ApiOperation("处理退款")
    @PostMapping("/refund/process/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> processRefund(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long orderId,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String comment) {
        orderService.processRefund(orderId, approved, userPrincipal.getUserId(), userPrincipal.getUsername(), comment);
        return Result.success(approved ? "退款成功" : "拒绝退款", null);
    }

    @ApiOperation("获取订单统计")
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Map<String, Long>> getOrderStats(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        Map<String, Long> stats = orderService.getOrderCountStats(userPrincipal.getUserId());
        return Result.success(stats);
    }
}
