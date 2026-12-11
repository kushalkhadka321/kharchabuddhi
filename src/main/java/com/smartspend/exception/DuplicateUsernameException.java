package com.smartspend.exception;

// Thrown when someone registers with a username that already exists
public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException(String message) {
        super(message);
    }
}