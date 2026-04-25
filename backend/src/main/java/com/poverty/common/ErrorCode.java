package com.poverty.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_ALREADY_EXISTS(1004, "用户名已存在"),
    USER_NOT_LOGIN(1005, "用户未登录"),
    TOKEN_EXPIRED(1006, "令牌已过期"),
    TOKEN_INVALID(1007, "令牌无效"),

    FARMER_NOT_FOUND(2001, "农户信息不存在"),
    FARMER_ALREADY_EXISTS(2002, "该用户已注册为农户"),

    PRODUCT_NOT_FOUND(3001, "农产品不存在"),
    PRODUCT_STOCK_INSUFFICIENT(3002, "农产品库存不足"),
    PRODUCT_NOT_ON_SALE(3003, "农产品未上架"),

    PROJECT_NOT_FOUND(4001, "扶贫项目不存在"),
    PROJECT_STATUS_ERROR(4002, "项目状态错误"),
    FUNDS_INSUFFICIENT(4003, "项目资金不足"),

    ORDER_NOT_FOUND(5001, "订单不存在"),
    ORDER_STATUS_ERROR(5002, "订单状态错误"),
    ORDER_CANNOT_CANCEL(5003, "订单不能取消"),
    CART_EMPTY(5004, "购物车为空");

    private final Integer code;
    private final String message;
}
