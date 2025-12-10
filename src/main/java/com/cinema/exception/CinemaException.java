package com.cinema.exception;

/**
 * Base exception class for Cinema Ticket Ordering System
 */
public class CinemaException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public CinemaException(String message) {
        super(message);
    }
    
    public CinemaException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Exception thrown when show operations are invalid
 */
class ShowOperationException extends CinemaException {
    private static final long serialVersionUID = 1L;
    
    public ShowOperationException(String message) {
        super(message);
    }
}

/**
 * Exception thrown when booking operations fail
 */
class BookingException extends CinemaException {
    private static final long serialVersionUID = 1L;
    
    public BookingException(String message) {
        super(message);
    }
}

/**
 * Exception thrown when cancellation operations fail
 */
class CancellationException extends CinemaException {
    private static final long serialVersionUID = 1L;
    
    public CancellationException(String message) {
        super(message);
    }
} 