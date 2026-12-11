package com.smartspend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletResponse;

// Catches exceptions thrown by ANY controller and shows a friendly page
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // The database refused the data (duplicate value, missing link...). Spring picks this
    // handler first because it is more specific than DataAccessException.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleConflict(DataIntegrityViolationException ex, HttpServletResponse response, Model model) {
        log.error("Data conflict", ex);
        response.setStatus(HttpStatus.CONFLICT.value());
        model.addAttribute("status", 409);
        model.addAttribute("title", "Could not save");
        model.addAttribute("message", "This change conflicts with existing data. Please go back and check your input.");
        return "error";
    }

    // The database is down or a query failed
    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseError(DataAccessException ex, HttpServletResponse response, Model model) {
        log.error("Database error", ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("status", 500);
        model.addAttribute("title", "Database problem");
        model.addAttribute("message", "We could not reach the database. Please try again in a moment.");
        return "error";
    }
}