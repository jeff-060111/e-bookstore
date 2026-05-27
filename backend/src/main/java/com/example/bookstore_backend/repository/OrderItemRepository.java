package com.example.bookstore_backend.repository;

import com.example.bookstore_backend.entity.OrderItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends CrudRepository<OrderItem, Long> {
    
    // 根据订单ID查找订单项
    List<OrderItem> findByOrderId(Long orderId);
    
    // 根据订单ID和书籍ID查找订单项
    OrderItem findByOrderIdAndBookId(Long orderId, Integer bookId);
    
    // 根据订单ID删除订单项
    void deleteByOrderId(Long orderId);
}