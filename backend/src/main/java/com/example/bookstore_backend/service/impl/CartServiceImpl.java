package com.example.bookstore_backend.service.impl;

import com.example.bookstore_backend.entity.CartItem;
import com.example.bookstore_backend.repository.BookRepository;
import com.example.bookstore_backend.repository.CartItemRepository;
import com.example.bookstore_backend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CartServiceImpl implements CartService {
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private BookRepository bookRepository;

    @Override
    @Transactional
    public CartItem addToCart(Long userId, Integer bookId, Integer quantity) {
        // 检查是否已经在购物车中
        CartItem existingItem = cartItemRepository.findByUserIdAndBookId(userId, bookId);
        
        if (existingItem != null) {
            // 如果已存在，更新数量
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            return cartItemRepository.save(existingItem);
        } else {
            // 如果不存在，创建新的购物车项
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setBookId(bookId);
            cartItem.setQuantity(quantity);
            return cartItemRepository.save(cartItem);
        }
    }

    @Override
    public List<Map<String, Object>> getCartItems(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (CartItem cartItem : cartItems) {
            Map<String, Object> item = new HashMap<>();
            item.put("cartItemId", cartItem.getId());
            item.put("userId", cartItem.getUserId());
            item.put("bookId", cartItem.getBookId());
            item.put("quantity", cartItem.getQuantity());
            item.put("addedAt", cartItem.getAddedAt());
            
            // 获取书籍详情
            bookRepository.findById(cartItem.getBookId()).ifPresent(book -> {
                item.put("title", book.getTitle());
                item.put("author", book.getAuthor());
                item.put("price", book.getPrice());
                item.put("image", book.getImage());
            });
            
            result.add(item);
        }
        
        return result;
    }

    @Override
    @Transactional
    public CartItem updateCartItem(Long userId, Integer bookId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findByUserIdAndBookId(userId, bookId);
        
        if (cartItem != null) {
            if (quantity <= 0) {
                // 如果数量为0或负数，删除该项
                cartItemRepository.delete(cartItem);
                return null;
            } else {
                cartItem.setQuantity(quantity);
                return cartItemRepository.save(cartItem);
            }
        }
        
        return null;
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Integer bookId) {
        cartItemRepository.deleteByUserIdAndBookId(userId, bookId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    @Override
    public int getCartItemCount(Long userId) {
        return cartItemRepository.countByUserId(userId);
    }
}