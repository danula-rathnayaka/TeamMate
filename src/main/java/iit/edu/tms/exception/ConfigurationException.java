package iit.edu.tms.exception;

// Custom exception for configuration-related errors
public class ConfigurationException extends Exception {
    // Constructor for exceptions with only a message
    public ConfigurationException(String message) {
        super(message);
    }

    // Constructor for exceptions with message and underlying cause
    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
