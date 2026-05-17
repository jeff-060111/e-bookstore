package com.example.bookstore_backend.service.impl;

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
    public User register(User user) {
        // 检查用户名是否已存在
        User existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置创建时间
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    @Override
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        return user;
    }
    
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public User updateUserInfo(Long userId, User updatedData) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        User user = optionalUser.get();
        // 用户名不可修改
        if (updatedData.getEmail() != null) user.setEmail(updatedData.getEmail());
        if (updatedData.getGender() != null) user.setGender(updatedData.getGender());
        if (updatedData.getNationality() != null) user.setNationality(updatedData.getNationality());
        if (updatedData.getNote() != null) user.setNote(updatedData.getNote());
        return userRepository.save(user);
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
