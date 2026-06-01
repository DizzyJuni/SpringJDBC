package com.dmitiry.spring_data_jdbc.controller;

import com.dmitiry.spring_data_jdbc.domain.Book;
import com.dmitiry.spring_data_jdbc.service.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookServiceImpl bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void successGetBookById() throws Exception {
        Long id = 1L;
        Book book = new Book("Title", "Author", 2020);
        book.setId(id);

        when(bookService.getBookById(id)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.author").value("Author"))
                .andExpect(jsonPath("$.publicationYear").value(2020));

        verify(bookService, times(1)).getBookById(id);
    }

    @Test
    public void failGetBookById() throws Exception {
        Long id = 99L;
        when(bookService.getBookById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound());
        verify(bookService, times(1)).getBookById(id);
    }

    @Test
    public void successCreateBook() throws Exception {
        Book bookToSave = new Book("Title", "Author", 2020);
        Book savedBook = new Book("Title", "Author", 2020);
        savedBook.setId(1L);

        when(bookService.createBook(any(Book.class))).thenReturn(savedBook);
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookToSave)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(savedBook.getId()))
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.author").value("Author"))
                .andExpect(jsonPath("$.publicationYear").value(2020));

        verify(bookService, times(1)).createBook(any(Book.class));
    }

    @Test
    public void failCreateBook() throws Exception {
        Book bookToSave = new Book("", "Author", 2020);
        when(bookService.createBook(any(Book.class)))
                .thenThrow(new IllegalArgumentException("Title must not be empty"));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookToSave)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Title must not be empty"));

        verify(bookService, times(1)).createBook(any(Book.class));
    }
}
