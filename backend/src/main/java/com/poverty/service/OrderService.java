package com.poverty.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poverty.common.ErrorCode;
import com.poverty.common.PageResult;
import com.poverty.dto.CreateOrderDTO;
import com.poverty.dto.OrderItemDTO;
import com.poverty.entity.*;
import com.poverty.exception.BusinessException;
import com.poverty.mapper.OrderItemMapper;
import com.poverty.mapper.OrderStatusLogMapper;
import com.poverty.mapper.OrdersMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OrderService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderStatusLogMapper statusLogMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private CartService cartService;

    private static final String ORDER_PREFIX = "PO";

    public PageResult<Orders> getOrderPage(Long current, Long size, Long userId, Long farmerId,
            String orderStatus, String orderNo, String sortField, Boolean isAsc) {
        Page<Orders> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, Orders::getUserId, userId)
               .eq(StringUtils.hasText(orderStatus), Orders::getOrderStatus, orderStatus)
               .like(StringUtils.hasText(orderNo), Orders::getOrderNo, orderNo)
               .eq(Orders::getStatus, 1);
        
        if (StringUtils.hasText(sortField)) {
            if (Boolean.TRUE.equals(isAsc)) {
                wrapper.orderByAsc(getSortField(sortField));
            } else {
                wrapper.orderByDesc(getSortField(sortField));
            }
        } else {
            wrapper.orderByDesc(Orders::getCreateTime);
        }
        
        Page<Orders> result = ordersMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent(), result.getPages());
    }

    private com.baomidou.mybatisplus.core.toolkit.support.SFunction<Orders, ?> getSortField(String field) {
        switch (field) {
            case "payTime":
                return Orders::getPayTime;
            case "createTime":
            default:
                return Orders::getCreateTime;
        }
    }

    public Orders getOrderById(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    public Orders getOrderByNo(String orderNo) {
        return ordersMapper.selectOne(
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getOrderNo, orderNo)
                        .eq(Orders::getStatus, 1)
        );
    }

    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, orderId)
                        .eq(OrderItem::getStatus, 1)
        );
    }

    public List<OrderStatusLog> getOrderStatusLogs(Long orderId) {
        return statusLogMapper.selectList(
                new LambdaQueryWrapper<OrderStatusLog>()
                        .eq(OrderStatusLog::getOrderId, orderId)
                        .eq(OrderStatusLog::getStatus, 1)
                        .orderByAsc(OrderStatusLog::getCreateTime)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, String userType, CreateOrderDTO dto) {
        log.info("创建订单: userId={}, userType={}", userId, userType);
        
        Address address = addressService.getAddressById(dto.getAddressId(), userId);
        if (address == null) {
            throw new BusinessException("收货地址不存在");
        }
        
        List<Map<String, Object>> cartItems = new ArrayList<>();
        
        if (!CollectionUtils.isEmpty(dto.getCartIds())) {
            List<Cart> cartList = cartService.getSelectedCartList(userId);
            if (CollectionUtils.isEmpty(cartList)) {
                throw new BusinessException(ErrorCode.CART_EMPTY);
            }
            
            for (Cart cart : cartList) {
                if (dto.getCartIds().contains(cart.getId())) {
                    Product product = productService.getProductById(cart.getProductId());
                    if (product == null || product.getStatus() != 1 || !"APPROVED".equals(product.getAuditStatus())) {
                        throw new BusinessException("商品已下架或不存在");
                    }
                    if (product.getStock() < cart.getQuantity()) {
                        throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
                    }
                    
                    Map<String, Object> item = new HashMap<>();
                    item.put("product", product);
                    item.put("quantity", cart.getQuantity());
                    cartItems.add(item);
                }
            }
        }
        
        if (!CollectionUtils.isEmpty(dto.getItems())) {
            for (OrderItemDTO itemDTO : dto.getItems()) {
                Product product = productService.getProductById(itemDTO.getProductId());
                if (product == null || product.getStatus() != 1 || !"APPROVED".equals(product.getAuditStatus())) {
                    throw new BusinessException("商品已下架或不存在");
                }
                if (product.getStock() < itemDTO.getQuantity()) {
                    throw new BusinessException(ErrorCode.PRODUCT_STOCK_INSUFFICIENT);
                }
                
                Map<String, Object> item = new HashMap<>();
                item.put("product", product);
                item.put("quantity", itemDTO.getQuantity());
                cartItems.add(item);
            }
        }
        
        if (CollectionUtils.isEmpty(cartItems)) {
            throw new BusinessException("未选择商品");
        }
        
        String orderNo = generateOrderNo();
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalQuantity = 0;
        
        for (Map<String, Object> item : cartItems) {
            Product product = (Product) item.get("product");
            int quantity = (int) item.get("quantity");
            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(quantity)));
            totalQuantity += quantity;
        }
        
        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setUserType(userType);
        order.setEnterpriseName(dto.getEnterpriseName());
        order.setEnterpriseContact(dto.getEnterpriseContact());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayableAmount(totalAmount);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setQuantity(totalQuantity);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverProvince(address.getProvince());
        order.setReceiverCity(address.getCity());
        order.setReceiverDistrict(address.getDistrict());
        order.setReceiverAddress(address.getDetailAddress());
        order.setFullAddress(address.getFullAddress());
        order.setOrderStatus("PENDING_PAYMENT");
        order.setRemark(dto.getRemark());
        order.setStatus(1);
        
        ordersMapper.insert(order);
        
        for (Map<String, Object> item : cartItems) {
            Product product = (Product) item.get("product");
            int quantity = (int) item.get("quantity");
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(product.getId());
            orderItem.setFarmerId(product.getFarmerId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getCoverImage());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setUnit(product.getUnit());
            orderItem.setTotalAmount(product.getPrice().multiply(new BigDecimal(quantity)));
            orderItem.setSpecifications(product.getSpecifications());
            orderItem.setOrigin(product.getOrigin());
            orderItem.setStatus(1);
            
            orderItemMapper.insert(orderItem);
            
            productService.decreaseStock(product.getId(), quantity);
        }
        
        createStatusLog(order.getId(), orderNo, null, "PENDING_PAYMENT", "SYSTEM", null, "系统", "创建订单", "订单创建成功");
        
        if (!CollectionUtils.isEmpty(dto.getCartIds())) {
            cartService.clearSelectedCart(userId);
        }
        
        log.info("订单创建成功: orderNo={}", orderNo);
        return orderNo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId, String payType) {
        log.info("支付订单: userId={}, orderId={}", userId, orderId);
        
        Orders order = getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus("PAID");
        updateOrder.setPayType(payType);
        updateOrder.setPayTime(LocalDateTime.now());
        updateOrder.setPaidAmount(order.getPayableAmount());
        
        ordersMapper.updateById(updateOrder);
        
        createStatusLog(orderId, order.getOrderNo(), "PENDING_PAYMENT", "PAID", "USER", userId, "用户", "支付订单", "支付成功");
        
        log.info("订单支付成功: orderId={}", orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void shipOrder(Long orderId, String logisticsCompany, String logisticsNo, Long operatorId, String operatorName) {
        log.info("发货: orderId={}", orderId);
        
        Orders order = getOrderById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"PAID".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus("SHIPPED");
        updateOrder.setLogisticsCompany(logisticsCompany);
        updateOrder.setLogisticsNo(logisticsNo);
        updateOrder.setShipTime(LocalDateTime.now());
        
        ordersMapper.updateById(updateOrder);
        
        createStatusLog(orderId, order.getOrderNo(), "PAID", "SHIPPED", "ADMIN", operatorId, operatorName, "发货", "物流公司：" + logisticsCompany + "，物流单号：" + logisticsNo);
        
        log.info("订单发货成功: orderId={}", orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long userId, Long orderId) {
        log.info("确认收货: userId={}, orderId={}", userId, orderId);
        
        Orders order = getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"SHIPPED".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus("DELIVERED");
        updateOrder.setReceiveTime(LocalDateTime.now());
        
        ordersMapper.updateById(updateOrder);
        
        createStatusLog(orderId, order.getOrderNo(), "SHIPPED", "DELIVERED", "USER", userId, "用户", "确认收货", "订单已完成");
        
        log.info("订单确认收货成功: orderId={}", orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId, String cancelReason) {
        log.info("取消订单: userId={}, orderId={}", userId, orderId);
        
        Orders order = getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus("CANCELLED");
        updateOrder.setCancelTime(LocalDateTime.now());
        updateOrder.setCancelReason(cancelReason);
        
        ordersMapper.updateById(updateOrder);
        
        List<OrderItem> items = getOrderItems(orderId);
        for (OrderItem item : items) {
            productService.increaseStock(item.getProductId(), item.getQuantity());
        }
        
        createStatusLog(orderId, order.getOrderNo(), "PENDING_PAYMENT", "CANCELLED", "USER", userId, "用户", "取消订单", "取消原因：" + cancelReason);
        
        log.info("订单取消成功: orderId={}", orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(Long userId, Long orderId, String reason) {
        log.info("申请退款: userId={}, orderId={}", userId, orderId);
        
        Orders order = getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"PAID".equals(order.getOrderStatus()) && !"SHIPPED".equals(order.getOrderStatus()) && !"DELIVERED".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        String oldStatus = order.getOrderStatus();
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus("REFUNDING");
        
        ordersMapper.updateById(updateOrder);
        
        createStatusLog(orderId, order.getOrderNo(), oldStatus, "REFUNDING", "USER", userId, "用户", "申请退款", "退款原因：" + reason);
        
        log.info("订单申请退款成功: orderId={}", orderId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void processRefund(Long orderId, Boolean approved, Long operatorId, String operatorName, String comment) {
        log.info("处理退款: orderId={}, approved={}", orderId, approved);
        
        Orders order = getOrderById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        if (!"REFUNDING".equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        String newStatus = approved ? "REFUNDED" : order.getOrderStatus();
        
        Orders updateOrder = new Orders();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus(newStatus);
        
        ordersMapper.updateById(updateOrder);
        
        if (approved) {
            List<OrderItem> items = getOrderItems(orderId);
            for (OrderItem item : items) {
                productService.increaseStock(item.getProductId(), item.getQuantity());
            }
        }
        
        createStatusLog(orderId, order.getOrderNo(), "REFUNDING", newStatus, "ADMIN", operatorId, operatorName, 
                approved ? "退款成功" : "拒绝退款", comment);
        
        log.info("订单退款处理完成: orderId={}", orderId);
    }

    private void createStatusLog(Long orderId, String orderNo, String fromStatus, String toStatus,
            String operatorType, Long operatorId, String operatorName, String operationDesc, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setOperationDesc(operationDesc);
        log.setRemark(remark);
        log.setStatus(1);
        
        statusLogMapper.insert(log);
    }

    private String generateOrderNo() {
        return ORDER_PREFIX + System.currentTimeMillis() + IdUtil.getSnowflakeNextIdStr().substring(12);
    }

    public Map<String, Object> getOrderDetail(Long orderId, Long userId) {
        Orders order = getOrderById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        List<OrderItem> items = getOrderItems(orderId);
        List<OrderStatusLog> logs = getOrderStatusLogs(orderId);
        
        Map<String, Object> detail = new HashMap<>();
        detail.put("order", order);
        detail.put("items", items);
        detail.put("statusLogs", logs);
        
        return detail;
    }

    public Long getOrderCountByStatus(Long userId, String orderStatus) {
        return ordersMapper.selectCount(
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getUserId, userId)
                        .eq(StringUtils.hasText(orderStatus), Orders::getOrderStatus, orderStatus)
                        .eq(Orders::getStatus, 1)
        );
    }

    public Map<String, Long> getOrderCountStats(Long userId) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", ordersMapper.selectCount(
                new LambdaQueryWrapper<Orders>().eq(Orders::getUserId, userId).eq(Orders::getStatus, 1)
        ));
        stats.put("pendingPayment", getOrderCountByStatus(userId, "PENDING_PAYMENT"));
        stats.put("paid", getOrderCountByStatus(userId, "PAID"));
        stats.put("shipped", getOrderCountByStatus(userId, "SHIPPED"));
        stats.put("delivered", getOrderCountByStatus(userId, "DELIVERED"));
        stats.put("refunding", getOrderCountByStatus(userId, "REFUNDING"));
        return stats;
    }
}
