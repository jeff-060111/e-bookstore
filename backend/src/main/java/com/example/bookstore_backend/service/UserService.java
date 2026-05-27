package com.example.bookstore_backend.service;

import com.example.bookstore_backend.dto.UserDTO;
import com.example.bookstore_backend.dto.UserRegisterRequest;
import com.example.bookstore_backend.entity.User;
import java.util.Optional;

public interface UserService {

    // 注册，接收 DTO，返回 DTO
    UserDTO register(UserRegisterRequest request);

    // 登录验证（内部需要 Entity），返回 DTO
    UserDTO login(String username, String password);

    // 以下方法 Controller 内部仍然需要 Entity（Session 等用途），暂时保留
    User findByUsername(String username);

    UserDTO updateUserInfo(Long userId, User updatedData);

    Optional<User> findById(Long id);
}