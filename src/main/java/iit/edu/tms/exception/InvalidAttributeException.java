package iit.edu.tms.exception;

// Custom runtime exception for invalid or unexpected attribute values
public class InvalidAttributeException extends RuntimeException {
    // Constructor for exceptions with only a message
    public InvalidAttributeException(String message) {
        super(message);
    }

    // Constructor for exceptions with message and underlying cause
    public InvalidAttributeException(String message, Throwable cause) {
        super(message, cause);
    }
}
