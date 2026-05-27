package com.example.bookstore_backend.controller;

import com.example.bookstore_backend.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:5173")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    // GET /api/v1/books - 获取所有书籍列表
    @GetMapping("/books")
    public ResponseEntity<?> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }
    
    // GET /api/v1/book/{id} - 获取单本书籍详情
    @GetMapping("/book/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Integer id) {
        Optional<?> book = bookService.getBookById(id);
        
        if (book.isPresent()) {
            return ResponseEntity.ok(book.get());
        } else {
            return ResponseEntity.status(404).body(java.util.Map.of("error", "书籍不存在"));
        }
    }
    
    // GET /api/v1/books/category/{category} - 按分类获取书籍
    @GetMapping("/books/category/{category}")
    public ResponseEntity<?> getBooksByCategory(@PathVariable String category) {
        return ResponseEntity.ok(bookService.getBooksByCategory(category));
    }
    
    // GET /api/v1/books/search - 搜索书籍
    @GetMapping("/books/search")
    public ResponseEntity<?> searchBooks(@RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }
}