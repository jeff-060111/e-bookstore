package com.example.bookstore_backend.repository;

import com.example.bookstore_backend.entity.Book;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

// import java.util.List;

@Repository
public interface BookRepository extends CrudRepository<Book, Integer> {

    // CrudRepository 自带的 findAll() 方法已经够用
    // 如果需要按分类查询，可以添加：
    // List<Book> findByCategory(String category);
}
