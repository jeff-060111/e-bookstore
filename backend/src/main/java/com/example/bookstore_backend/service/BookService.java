package com.example.bookstore_backend.service;

import com.example.bookstore_backend.entity.Book;
import java.util.List;
import java.util.Optional;

public interface BookService {
    
    // 获取所有书籍列表
    List<Book> getAllBooks();
    
    // 根据ID获取书籍详情
    Optional<Book> getBookById(Integer id);
    
    // 根据分类获取书籍
    List<Book> getBooksByCategory(String category);
    
    // 搜索书籍（标题或作者）
    List<Book> searchBooks(String keyword);
}