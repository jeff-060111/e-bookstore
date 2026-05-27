package com.example.bookstore_backend.repository;

import com.example.bookstore_backend.entity.CartItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends CrudRepository<CartItem, Long> {
    
    // 根据用户ID查找购物车项
    List<CartItem> findByUserId(Long userId);
    
    // 根据用户ID和书籍ID查找购物车项（用于判断是否已存在）
    CartItem findByUserIdAndBookId(Long userId, Integer bookId);
    
    // 根据用户ID删除购物车项
    void deleteByUserIdAndBookId(Long userId, Integer bookId);
    
    // 根据用户ID删除所有购物车项（清空购物车）
    void deleteByUserId(Long userId);
    
    // 统计用户购物车中的商品数量
    int countByUserId(Long userId);
}