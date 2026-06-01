package com.dmitiry.spring_data_jdbc.service;


import com.dmitiry.spring_data_jdbc.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {

    List<Book> getAllBooks();

    Optional<Book> getBookById(Long id);

    Book createBook(Book book);

    Book updateBook(Long id,Book book);

    void deleteBookById(Long id);
}
