package com.library_management.controllers;

public class LibraryNotFoundException extends RuntimeException {
    public LibraryNotFoundException(String entity, Long id) {
        super("Could not find " + entity + " with id: " + id);
    }

    public LibraryNotFoundException(String message) {
        super(message);
    }
}
