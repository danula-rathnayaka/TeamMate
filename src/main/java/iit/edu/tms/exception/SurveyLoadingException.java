package iit.edu.tms.exception;

public class SurveyLoadingException extends Exception {
    public SurveyLoadingException(String message) {
        super(message);
    }

    public SurveyLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
