package iit.edu.tms.exception;

// Custom exception for errors during CSV importing
public class CSVImportException extends Exception {
    // Constructor for exceptions with only an error message
    public CSVImportException(String message) {
        super(message);
    }

    // Constructor for exceptions with message and underlying cause
    public CSVImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
