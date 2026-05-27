package com.example.bookstore_backend.service.impl;

import com.example.bookstore_backend.entity.Order;
import com.example.bookstore_backend.entity.OrderItem;
import com.example.bookstore_backend.repository.BookRepository;
import com.example.bookstore_backend.repository.OrderItemRepository;
import com.example.bookstore_backend.repository.OrderRepository;
import com.example.bookstore_backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    private Random random = new Random();
    
    @Override
    @Transactional
    public Order createOrder(Long userId, List<Map<String, Object>> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("购物车为空，无法创建订单");
        }
        
        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus("pending");
        order.setTotalAmount(BigDecimal.ZERO);
        
        // 保存订单，获取ID
        order = orderRepository.save(order);
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // 创建订单项
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (Map<String, Object> cartItem : cartItems) {
            Integer bookId = (Integer) cartItem.get("bookId");
            Integer quantity = (Integer) cartItem.get("quantity");
            Object priceObj = cartItem.get("price");
            BigDecimal price = null;
            if (priceObj instanceof BigDecimal) {
                price = (BigDecimal) priceObj;
            } else if (priceObj instanceof Number) {
                price = BigDecimal.valueOf(((Number) priceObj).doubleValue());
            }
            
            if (bookId != null && quantity != null && price != null) {
                // 计算小计
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));
                totalAmount = totalAmount.add(subtotal);
                
                // 创建订单项
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setBookId(bookId);
                orderItem.setQuantity(quantity);
                orderItem.setPrice(price);
                orderItems.add(orderItem);
            }
        }
        
        // 保存订单项
        orderItemRepository.saveAll(orderItems);
        
        // 更新订单总金额
        order.setTotalAmount(totalAmount);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Override
    public List<Map<String, Object>> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Order order : orders) {
            Map<String, Object> orderInfo = new HashMap<>();
            orderInfo.put("id", order.getId());
            orderInfo.put("orderNumber", order.getOrderNumber());
            orderInfo.put("userId", order.getUserId());
            orderInfo.put("totalAmount", order.getTotalAmount());
            orderInfo.put("status", order.getStatus());
            orderInfo.put("createdAt", order.getCreatedAt());
            
            // 获取订单项
            List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
            List<Map<String, Object>> items = new ArrayList<>();
            
            for (OrderItem orderItem : orderItems) {
                Map<String, Object> item = new HashMap<>();
                item.put("bookId", orderItem.getBookId());
                item.put("quantity", orderItem.getQuantity());
                item.put("price", orderItem.getPrice());
                
                // 获取书籍详情
                bookRepository.findById(orderItem.getBookId()).ifPresent(book -> {
                    item.put("title", book.getTitle());
                    item.put("author", book.getAuthor());
                    item.put("image", book.getImage());
                });
                
                items.add(item);
            }
            
            orderInfo.put("items", items);
            result.add(orderInfo);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getOrderDetail(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        
        if (order == null || !order.getUserId().equals(userId)) {
            return null;
        }
        
        Map<String, Object> orderInfo = new HashMap<>();
        orderInfo.put("id", order.getId());
        orderInfo.put("orderNumber", order.getOrderNumber());
        orderInfo.put("userId", order.getUserId());
        orderInfo.put("totalAmount", order.getTotalAmount());
        orderInfo.put("status", order.getStatus());
        orderInfo.put("createdAt", order.getCreatedAt());
        orderInfo.put("updatedAt", order.getUpdatedAt());
        
        // 获取订单项
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
        List<Map<String, Object>> items = new ArrayList<>();
        
        for (OrderItem orderItem : orderItems) {
            Map<String, Object> item = new HashMap<>();
            item.put("bookId", orderItem.getBookId());
            item.put("quantity", orderItem.getQuantity());
            item.put("price", orderItem.getPrice());
            
            // 获取书籍详情
            bookRepository.findById(orderItem.getBookId()).ifPresent(book -> {
                item.put("title", book.getTitle());
                item.put("author", book.getAuthor());
                item.put("image", book.getImage());
                item.put("description", book.getDescription());
            });
            
            items.add(item);
        }
        
        orderInfo.put("items", items);
        return orderInfo;
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Long userId, Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        
        if (order != null && order.getUserId().equals(userId)) {
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        
        return null;
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        
        if (order != null && order.getUserId().equals(userId) && "pending".equals(order.getStatus())) {
            order.setStatus("cancelled");
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            return true;
        }
        
        return false;
    }

    @Override
    public String generateOrderNumber() {
        // 生成格式：年月日时分秒+随机数
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String randomNum = String.format("%04d", random.nextInt(10000));
        return "ORD" + timestamp + randomNum;
    }
}