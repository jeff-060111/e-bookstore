package com.example.bookstore_backend.service;

import com.example.bookstore_backend.entity.CartItem;
import java.util.List;
import java.util.Map;

public interface CartService {
    
    // 添加商品到购物车
    CartItem addToCart(Long userId, Integer bookId, Integer quantity);
    
    // 获取用户购物车列表
    List<Map<String, Object>> getCartItems(Long userId);
    
    // 更新购物车商品数量
    CartItem updateCartItem(Long userId, Integer bookId, Integer quantity);
    
    // 从购物车移除商品
    void removeFromCart(Long userId, Integer bookId);
    
    // 清空购物车
    void clearCart(Long userId);
    
    // 获取购物车商品数量
    int getCartItemCount(Long userId);
}