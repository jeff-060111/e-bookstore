package com.example.bookstore_backend.controller;

import com.example.bookstore_backend.dto.UserDTO;
import com.example.bookstore_backend.entity.Order;
import com.example.bookstore_backend.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    // 获取当前登录用户ID的辅助方法
    private Long getCurrentUserId(HttpServletRequest request) {
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("user");
        if (userDTO == null) {
            throw new RuntimeException("未登录");
        }
        return userDTO.getId();
    }
    
    // POST /api/v1/orders - 创建订单
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody List<Map<String, Object>> cartItems, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            
            if (cartItems == null || cartItems.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "购物车为空，无法创建订单"));
            }
            
            Order order = orderService.createOrder(userId, cartItems);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "创建订单失败：" + e.getMessage()));
        }
    }
    
    // GET /api/v1/orders - 获取用户订单列表
    @GetMapping("/orders")
    public ResponseEntity<?> getUserOrders(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            return ResponseEntity.ok(orderService.getUserOrders(userId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "获取订单列表失败：" + e.getMessage()));
        }
    }
    
    // GET /api/v1/orders/{id} - 获取订单详情
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrderDetail(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Map<String, Object> orderDetail = orderService.getOrderDetail(userId, id);
            
            if (orderDetail == null) {
                return ResponseEntity.status(404).body(Map.of("error", "订单不存在或无权限访问"));
            }
            
            return ResponseEntity.ok(orderDetail);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "获取订单详情失败：" + e.getMessage()));
        }
    }
    
    // PUT /api/v1/orders/{id}/status - 更新订单状态
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            String status = (String) requestBody.get("status");
            
            if (status == null || status.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "状态不能为空"));
            }
            
            Order order = orderService.updateOrderStatus(userId, id, status);
            
            if (order == null) {
                return ResponseEntity.status(404).body(Map.of("error", "订单不存在或无权限修改"));
            }
            
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "更新订单状态失败：" + e.getMessage()));
        }
    }
    
    // PUT /api/v1/orders/{id}/cancel - 取消订单
    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            boolean success = orderService.cancelOrder(userId, id);
            
            if (success) {
                return ResponseEntity.ok(Map.of("message", "订单已取消"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "订单无法取消（可能已支付或已发货）"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "取消订单失败：" + e.getMessage()));
        }
    }
}
