package org.university.exception;

public class AppException extends Exception{
    private final String type; // VALIDATION / DATABASE / NOT_FOUND

    public AppException(String type, String message) {
        super(message);
        this.type = type;
    }

    public AppException(String type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
