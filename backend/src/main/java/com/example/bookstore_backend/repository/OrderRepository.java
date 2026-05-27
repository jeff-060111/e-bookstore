package com.example.bookstore_backend.repository;

import com.example.bookstore_backend.entity.Order;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends CrudRepository<Order, Long> {
    
    // 根据用户ID查找订单
    List<Order> findByUserId(Long userId);
    
    // 根据订单号查找订单
    Order findByOrderNumber(String orderNumber);
    
    // 根据用户ID和订单状态查找订单
    List<Order> findByUserIdAndStatus(Long userId, String status);
    
    // 根据用户ID按创建时间倒序查找订单
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}