package iit.edu.tms.exception;

// Custom exception for errors during team formation
public class TeamFormationException extends Exception {
    // Constructor for exceptions with only a message
    public TeamFormationException(String message) {
        super(message);
    }

    // Constructor for exceptions with message and underlying cause
    public TeamFormationException(String message, Throwable cause) {
        super(message, cause);
    }
}
