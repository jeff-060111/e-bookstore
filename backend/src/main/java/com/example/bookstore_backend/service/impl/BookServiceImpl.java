package com.example.bookstore_backend.service.impl;

import com.example.bookstore_backend.dto.BookDTO;
import com.example.bookstore_backend.entity.Book;
import com.example.bookstore_backend.repository.BookRepository;
import com.example.bookstore_backend.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepository bookRepository;

    @Override
    public List<BookDTO> getAllBooks() {
        return ((List<Book>) bookRepository.findAll())
                .stream()
                .map(BookDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<BookDTO> getBookById(Integer id) {
        return bookRepository.findById(id).map(BookDTO::fromEntity);
    }

    @Override
    public List<BookDTO> getBooksByCategory(String category) {
        return getAllBooks().stream()
                .filter(book -> book.getCategory() != null && book.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    @Override
    public List<BookDTO> searchBooks(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return getAllBooks().stream()
                .filter(book ->
                    (book.getTitle() != null && book.getTitle().toLowerCase().contains(lowerKeyword)) ||
                    (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toList());
    }
}