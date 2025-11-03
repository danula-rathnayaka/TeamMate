package iit.edu.tms.exception;

public class TeamFormationError extends Exception {
    public TeamFormationError(String message) {
        super(message);
    }

    public TeamFormationError(String message, Throwable cause) {
        super(message, cause);
    }
}