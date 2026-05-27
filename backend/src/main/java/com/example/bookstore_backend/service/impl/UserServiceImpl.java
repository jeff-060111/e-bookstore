package com.example.bookstore_backend.service.impl;

import com.example.bookstore_backend.dto.UserDTO;
import com.example.bookstore_backend.dto.UserRegisterRequest;
import com.example.bookstore_backend.entity.User;
import com.example.bookstore_backend.repository.UserRepository;
import com.example.bookstore_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDTO register(UserRegisterRequest request) {
        // 检查用户名是否已存在
        User existingUser = userRepository.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // DTO → Entity 转换
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        user.setNationality(request.getNationality());
        user.setNote(request.getNote());
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        return UserDTO.fromEntity(savedUser);
    }

    @Override
    public UserDTO login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        return UserDTO.fromEntity(user);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public UserDTO updateUserInfo(Long userId, User updatedData) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        User user = optionalUser.get();
        if (updatedData.getEmail() != null) user.setEmail(updatedData.getEmail());
        if (updatedData.getGender() != null) user.setGender(updatedData.getGender());
        if (updatedData.getNationality() != null) user.setNationality(updatedData.getNationality());
        if (updatedData.getNote() != null) user.setNote(updatedData.getNote());
        User savedUser = userRepository.save(user);
        return UserDTO.fromEntity(savedUser);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}