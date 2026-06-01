package com.dmitiry.spring_data_jdbc.service;

import com.dmitiry.spring_data_jdbc.domain.Book;
import com.dmitiry.spring_data_jdbc.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    public void successFindBookById() {

        Long id = 1L;
        Book book = new Book("Title", "Author", 2020);
        book.setId(id);

        when(bookRepository.findById(id)).thenReturn(Optional.of(book));

        Optional<Book> result = bookService.getBookById(id);

        assertTrue(result.isPresent());
        assertEquals("Title", result.get().getTitle());
        verify(bookRepository, times(1)).findById(id);
    }

    @Test
    public void successCreateBook() {
        Book bookToSave = new Book("Title", "Author", 2020);
        Book savedBook = new Book("Title", "Author", 2020);
        savedBook.setId(1L);

        when(bookRepository.save(bookToSave)).thenReturn(savedBook);
        Book result = bookService.createBook(bookToSave);

        assertNotNull(result.getId());
        assertEquals("Title", result.getTitle());
        verify(bookRepository, times(1)).save(bookToSave);
    }

    @Test
    public void failFindBookById() {
        Long id = 99L;
        when(bookRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(id);

        assertTrue(result.isEmpty());
        verify(bookRepository, times(1)).findById(id);
    }

    @Test
    public void failCreateBook() {
        Book bookToSave = new Book("", "Author", 2020);

        assertThrows(IllegalArgumentException.class, () -> bookService.createBook(bookToSave));
        verify(bookRepository, never()).save(any());
    }
}
