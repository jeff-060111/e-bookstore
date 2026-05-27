import { useState, useEffect } from 'react';

export function useBooks() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // 从后端 API 获取书籍数据
    fetch('http://localhost:8080/api/v1/books')
      .then(response => response.json())
      .then(data => {
        setBooks(data);
        setLoading(false);
      })
      .catch(error => {
        console.error('获取书籍失败:', error);
        setLoading(false);
      });
  }, []);

  const getBookById = (id) => {
    return books.find(book => book.id === parseInt(id));
  };

  return { books, loading, getBookById };
}
