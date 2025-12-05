package iit.edu.tms.exception;

// Custom runtime exception for repository storage related failures
public class RepositoryException extends RuntimeException {
    // Constructor for exceptions with only a message
    public RepositoryException(String message) {
        super(message);
    }

    // Constructor for exceptions with message and underlying cause
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
