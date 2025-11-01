package iit.edu.tms.exception;

public class CSVImportException extends Exception {
    public CSVImportException(String message) {
        super(message);
    }

    public CSVImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
