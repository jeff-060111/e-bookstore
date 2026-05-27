package com.example.bookstore_backend.service;

import com.example.bookstore_backend.dto.BookDTO;
import java.util.List;
import java.util.Optional;

public interface BookService {

    List<BookDTO> getAllBooks();

    Optional<BookDTO> getBookById(Integer id);

    List<BookDTO> getBooksByCategory(String category);

    List<BookDTO> searchBooks(String keyword);
}