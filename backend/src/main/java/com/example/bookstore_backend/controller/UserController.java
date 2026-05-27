package com.example.bookstore_backend.controller;

import com.example.bookstore_backend.dto.UserDTO;
import com.example.bookstore_backend.dto.UserLoginRequest;
import com.example.bookstore_backend.dto.UserRegisterRequest;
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
    public ResponseEntity<?> register(@RequestBody UserRegisterRequest request) {
        try {
            UserDTO savedUser = userService.register(request);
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
    public ResponseEntity<?> login(@RequestBody UserLoginRequest loginRequest, HttpServletRequest request) {
        try {
            UserDTO user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
            // 登录成功，将用户DTO存入Session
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
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("user");

        if (userDTO == null) {
            return ResponseEntity.status(401).body(Map.of("error", "未登录"));
        }

        // 从数据库重新查询最新数据
        User dbUser = userService.findByUsername(userDTO.getUsername());

        if (dbUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "用户不存在"));
        }

        // 使用DTO，安全地返回用户信息（不含密码）
        UserDTO freshUser = UserDTO.fromEntity(dbUser);
        return ResponseEntity.ok(freshUser);
    }

    // PUT /api/v1/users/me - 更新当前登录用户信息
    @PutMapping("/users/me")
    public ResponseEntity<?> updateCurrentUser(@RequestBody User updatedUser, HttpServletRequest request) {
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("user");

        if (userDTO == null) {
            return ResponseEntity.status(401).body(Map.of("error", "未登录"));
        }

        try {
            UserDTO updatedDTO = userService.updateUserInfo(userDTO.getId(), updatedUser);
            // 同步更新Session中的用户信息
            request.getSession().setAttribute("user", updatedDTO);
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