package com.dmitiry.spring_data_jdbc.repository;

import com.dmitiry.spring_data_jdbc.domain.Book;
import com.dmitiry.spring_data_jdbc.exception.DatabaseException;
import com.dmitiry.spring_data_jdbc.exception.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepositoryImpl implements BookRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Book save(Book book) {
        String query = "INSERT INTO books (title, author, publication_year) VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setObject(3, book.getPublicationYear());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            book.setId(key.longValue());
        }
        return book;
    }

    @Override
    public Optional<Book> findById(Long id) {
        String query = "SELECT * FROM books WHERE id = ?";
        try {
            Book book = jdbcTemplate.queryForObject(query, (rs, rowNum) -> {
                Book b = new Book();
                b.setId(rs.getLong("id"));
                b.setTitle(rs.getString("title"));
                b.setAuthor(rs.getString("author"));
                b.setPublicationYear(rs.getInt("publication_year"));
                return b;
            }, id);
            return Optional.of(book);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Book> findAll() {
        String query = "SELECT * FROM books";
        return jdbcTemplate.query(query, (rs, rowNum) -> {
            Book book = new Book();
            book.setId(rs.getLong("id"));
            book.setTitle(rs.getString("title"));
            book.setAuthor(rs.getString("author"));
            book.setPublicationYear(rs.getObject("publication_year", Integer.class));
            return book;
        });
    }

    @Override
    @Transactional
    public Book update(Book book) {
        String query = "UPDATE books SET title=?, author=?, publication_year=? WHERE id=?";
        try {
            int updatedRows = jdbcTemplate.update(query,
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPublicationYear(),
                    book.getId()
            );

            if (updatedRows == 0) {
                throw new EntityNotFoundException(
                        String.format("Book with ID %d not found", book.getId())
                );
            }

            return book;

        } catch (DataAccessException e) {
            throw new DatabaseException("Failed to update book with id: " + book.getId(), e);
        }
    }


    @Override
    public void deleteById(Long id) {
        String query = "DELETE FROM books WHERE id=?";
        try {
            int deletedRows = jdbcTemplate.update(query, id);

            if (deletedRows == 0) {
                throw new EntityNotFoundException(String.format("Book with ID %d not found", id));
            }
        } catch (DataAccessException e) {
            throw new DatabaseException("Failed to delete book with id: " + id, e);
        }
    }
}
