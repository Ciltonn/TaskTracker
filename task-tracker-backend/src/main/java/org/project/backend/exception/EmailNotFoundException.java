package org.project.backend.exception;

public class EmailNotFoundException extends RuntimeException {
    public EmailNotFoundException (String message) {
        super(message);
    }
}
