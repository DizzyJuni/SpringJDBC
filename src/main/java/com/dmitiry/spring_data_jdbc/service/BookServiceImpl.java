package com.dmitiry.spring_data_jdbc.service;

import com.dmitiry.spring_data_jdbc.domain.Book;
import com.dmitiry.spring_data_jdbc.exception.EntityNotFoundException;
import com.dmitiry.spring_data_jdbc.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public Book createBook(Book book) {
        validateBook(book);
        return bookRepository.save(book);
    }

    @Override
    public Book updateBook(Long id, Book book) {
        if (bookRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Book with id " + id + " does not exist");
        }
        book.setId(id);
        validateBook(book);
        return bookRepository.update(book);

    }

    @Override
    public void deleteBookById(Long id) {
        bookRepository.deleteById(id);
    }

    private void validateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Author must not be empty");
        }
        if (book.getPublicationYear() == null) {
            throw new IllegalArgumentException("Publication year must not be null");
        }
        if (book.getPublicationYear() > LocalDateTime.now().getYear()) {
            throw new IllegalArgumentException("Publication year cannot be in the future");
        }
        if (book.getPublicationYear() < 0) {
            throw new IllegalArgumentException("Publication year cannot be negative");
        }
    }
}
