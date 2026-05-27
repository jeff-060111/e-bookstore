package com.example.bookstore_backend.controller;

import com.example.bookstore_backend.dto.UserDTO;
import com.example.bookstore_backend.entity.CartItem;
import com.example.bookstore_backend.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:5173")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    // 获取当前登录用户ID的辅助方法
    private Long getCurrentUserId(HttpServletRequest request) {
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("user");
        if (userDTO == null) {
            throw new RuntimeException("未登录");
        }
        return userDTO.getId();
    }
    
    // POST /api/v1/cart/add - 添加商品到购物车
    @PostMapping("/cart/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Integer bookId = (Integer) requestBody.get("bookId");
            Integer quantity = (Integer) requestBody.get("quantity");
            
            if (bookId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "bookId不能为空"));
            }
            
            if (quantity == null || quantity <= 0) {
                quantity = 1;
            }
            
            CartItem cartItem = cartService.addToCart(userId, bookId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "添加购物车失败：" + e.getMessage()));
        }
    }
    
    // GET /api/v1/cart - 获取购物车列表
    @GetMapping("/cart")
    public ResponseEntity<?> getCart(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            return ResponseEntity.ok(cartService.getCartItems(userId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "获取购物车失败：" + e.getMessage()));
        }
    }
    
    // PUT /api/v1/cart/update - 更新购物车商品数量
    @PutMapping("/cart/update")
    public ResponseEntity<?> updateCartItem(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Integer bookId = (Integer) requestBody.get("bookId");
            Integer quantity = (Integer) requestBody.get("quantity");
            
            if (bookId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "bookId不能为空"));
            }
            
            if (quantity == null || quantity <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "数量必须大于0"));
            }
            
            CartItem cartItem = cartService.updateCartItem(userId, bookId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "更新购物车失败：" + e.getMessage()));
        }
    }
    
    // DELETE /api/v1/cart/remove - 从购物车移除商品
    @DeleteMapping("/cart/remove")
    public ResponseEntity<?> removeFromCart(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Integer bookId = (Integer) requestBody.get("bookId");
            
            if (bookId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "bookId不能为空"));
            }
            
            cartService.removeFromCart(userId, bookId);
            return ResponseEntity.ok(Map.of("message", "商品已从购物车移除"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "移除购物车失败：" + e.getMessage()));
        }
    }
    
    // DELETE /api/v1/cart/clear - 清空购物车
    @DeleteMapping("/cart/clear")
    public ResponseEntity<?> clearCart(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            cartService.clearCart(userId);
            return ResponseEntity.ok(Map.of("message", "购物车已清空"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "清空购物车失败：" + e.getMessage()));
        }
    }
    
    // GET /api/v1/cart/count - 获取购物车商品数量
    @GetMapping("/cart/count")
    public ResponseEntity<?> getCartCount(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            int count = cartService.getCartItemCount(userId);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "获取购物车数量失败：" + e.getMessage()));
        }
    }
}
