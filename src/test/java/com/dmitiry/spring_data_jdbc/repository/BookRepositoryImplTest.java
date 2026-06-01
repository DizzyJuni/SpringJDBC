package com.dmitiry.spring_data_jdbc.repository;

import com.dmitiry.spring_data_jdbc.domain.Book;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(BookRepositoryImpl.class)
public class BookRepositoryImplTest {

    @Autowired
    private BookRepository bookRepository;

    @AfterEach
    public void tearDown() {
    }

    @Test
    public void successSaveBook() {
        Book book = new Book("Title", "Author", 2020);
        Book savedBook = bookRepository.save(book);

        assertNotNull(savedBook.getId());
        assertEquals(book.getTitle(), savedBook.getTitle());
        assertEquals(book.getAuthor(), savedBook.getAuthor());
        assertEquals(book.getPublicationYear(), savedBook.getPublicationYear());
    }

    @Test
    public void successFindBookById() {
        Book book = new Book("Title", "Author", 2020);
        Book savedBook = bookRepository.save(book);

        Optional<Book> foundBook = bookRepository.findById(savedBook.getId());

        assertTrue(foundBook.isPresent());
        assertEquals("Title", foundBook.get().getTitle());
        assertEquals("Author", foundBook.get().getAuthor());
        assertEquals(2020, foundBook.get().getPublicationYear());
    }

    @Test
    public void successDeleteBookById() {
        Book book = bookRepository.save(new Book("Title", "Author", 2020));
        Long id = book.getId();

        bookRepository.deleteById(id);

        Optional<Book> foundBook = bookRepository.findById(id);
        assertFalse(foundBook.isPresent());
    }
}
