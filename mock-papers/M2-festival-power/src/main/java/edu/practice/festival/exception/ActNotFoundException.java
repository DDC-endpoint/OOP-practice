package edu.practice.festival.exception;

public class ActNotFoundException extends RuntimeException {
    public ActNotFoundException(long id) {
        super("Act not found: " + id);
    }
}
