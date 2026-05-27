package com.example.bookstore_backend.dto;

import com.example.bookstore_backend.entity.Book;
import java.math.BigDecimal;

public class BookDTO {
    private Integer id;
    private String title;
    private String author;
    private BigDecimal price;
    private String image;
    private String description;
    private String category;

    public BookDTO() {
    }

    // Entity → DTO 转换
    public static BookDTO fromEntity(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());
        dto.setImage(book.getImage());
        dto.setDescription(book.getDescription());
        dto.setCategory(book.getCategory());
        return dto;
    }

    // Getters 和 Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}