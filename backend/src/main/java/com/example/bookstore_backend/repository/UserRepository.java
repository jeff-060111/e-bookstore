package com.example.bookstore_backend.repository;

import com.example.bookstore_backend.entity.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
    
    // 根据用户名查询用户（用于注册时检查用户名是否已存在）
    User findByUsername(String username);
}
