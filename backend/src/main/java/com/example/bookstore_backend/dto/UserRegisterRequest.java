package com.example.bookstore_backend.dto;

// 用户注册请求参数
public class UserRegisterRequest {
    private String username;
    private String password;
    private String email;
    private String gender;
    private String nationality;
    private String note;

    public UserRegisterRequest() {
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}