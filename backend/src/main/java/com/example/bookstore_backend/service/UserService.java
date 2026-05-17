package com.example.bookstore_backend.service;

import com.example.bookstore_backend.entity.User;
import java.util.Optional;

public interface UserService {
    
    // 用户注册
    User register(User user);
    
    // 用户登录（验证用户名和密码，返回用户对象）
    User login(String username, String password);
    
    // 根据用户名查询用户
    User findByUsername(String username);
    
    // 更新用户信息
    User updateUserInfo(Long userId, User updatedData);
    
    // 根据ID查询用户
    Optional<User> findById(Long id);
}
