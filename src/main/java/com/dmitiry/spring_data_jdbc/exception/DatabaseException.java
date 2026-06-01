package com.dmitiry.spring_data_jdbc.exception;

import org.springframework.dao.DataAccessException;

public class DatabaseException extends RuntimeException {
    public DatabaseException(String string, DataAccessException e) {
    }
}
