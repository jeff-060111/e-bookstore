package com.example.bookstore_backend.dto;

import com.example.bookstore_backend.entity.User;
import java.time.LocalDateTime;

// 返回给前端的用户信息（不含密码）
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String gender;
    private String nationality;
    private String note;
    private LocalDateTime createdAt;

    public UserDTO() {
    }

    // Entity → DTO 转换
    public static UserDTO fromEntity(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setGender(user.getGender());
        dto.setNationality(user.getNationality());
        dto.setNote(user.getNote());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    // Getters 和 Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}