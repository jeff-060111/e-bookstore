package com.example.bookstore_backend.service;

import com.example.bookstore_backend.entity.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {
    
    // 创建订单
    Order createOrder(Long userId, List<Map<String, Object>> cartItems);
    
    // 获取用户订单列表
    List<Map<String, Object>> getUserOrders(Long userId);
    
    // 获取订单详情
    Map<String, Object> getOrderDetail(Long userId, Long orderId);
    
    // 更新订单状态
    Order updateOrderStatus(Long userId, Long orderId, String status);
    
    // 取消订单
    boolean cancelOrder(Long userId, Long orderId);
    
    // 生成订单号
    String generateOrderNumber();
}