package com.smartspend.exception;

// Thrown when a category name already exists
public class DuplicateCategoryException extends RuntimeException {

    public DuplicateCategoryException(String message) {
        super(message);
    }
}