package com.example.bookstore_backend.controller;

import com.example.bookstore_backend.entity.User;
import com.example.bookstore_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/v1")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    // POST /api/v1/users/register - 用户注册
    @PostMapping("/users/register")
    public ResponseEntity<?> register(@RequestBody User user, HttpServletRequest request) {
        try {
            User savedUser = userService.register(user);
            return ResponseEntity.ok(Map.of(
                "message", "注册成功",
                "userId", savedUser.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // POST /api/v1/users/login - 用户登录
    @PostMapping("/users/login")
    public ResponseEntity<?> login(@RequestBody User loginUser, HttpServletRequest request) {
        try {
            User user = userService.login(loginUser.getUsername(), loginUser.getPassword());
            // 登录成功，将用户信息存入Session
            request.getSession().setAttribute("user", user);
            return ResponseEntity.ok(Map.of(
                "message", "登录成功",
                "username", user.getUsername()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // GET /api/v1/users/me - 获取当前登录用户信息
    @GetMapping("/users/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        
        User user = (User) request.getSession().getAttribute("user");
        
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "未登录"));
        }
        
        // 从数据库重新查询最新数据
        User dbUser = userService.findByUsername(user.getUsername());
        
        if (dbUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "用户不存在"));
        }
        
        // 不返回密码，但返回所有其他字段
        User userInfo = new User();
        userInfo.setId(dbUser.getId());
        userInfo.setUsername(dbUser.getUsername());
        userInfo.setEmail(dbUser.getEmail());
        userInfo.setGender(dbUser.getGender());
        userInfo.setNationality(dbUser.getNationality());
        userInfo.setNote(dbUser.getNote());
        userInfo.setCreatedAt(dbUser.getCreatedAt());
        
        return ResponseEntity.ok(userInfo);
    }
    
    // PUT /api/v1/users/me - 更新当前登录用户信息
    @PutMapping("/users/me")
    public ResponseEntity<?> updateCurrentUser(@RequestBody User updatedUser, HttpServletRequest request) {
        
        User user = (User) request.getSession().getAttribute("user");
        
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "未登录"));
        }
        
        try {
            User dbUser = userService.updateUserInfo(user.getId(), updatedUser);
            // 更新Session中的用户信息
            request.getSession().setAttribute("user", dbUser);
            return ResponseEntity.ok(Map.of("message", "更新成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // POST /api/v1/users/logout - 登出
    @PostMapping("/users/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return ResponseEntity.ok(Map.of("message", "已登出"));
    }
}
