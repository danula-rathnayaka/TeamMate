package iit.edu.tms.service.result;

import iit.edu.tms.model.Participant;

public record ParseResult(
        Participant participant,
        String errorMessage,
        String duplicateId,
        String duplicateEmail,
        int lineNumber
) {
    public static ParseResult success(Participant p, int lineNumber) {
        return new ParseResult(p, null, null, null, lineNumber);
    }

    public static ParseResult duplicateId(String id, int lineNumber) {
        return new ParseResult(null, null, id, null, lineNumber);
    }

    public static ParseResult duplicateEmail(String email, int lineNumber) {
        return new ParseResult(null, null, null, email, lineNumber);
    }

    public static ParseResult duplicateBoth(String id, String email, int lineNumber) {
        return new ParseResult(null, null, id, email, lineNumber);
    }

    public static ParseResult error(String errorMessage, int lineNumber) {
        return new ParseResult(null, errorMessage, null, null, lineNumber);
    }

    public boolean isSuccess() {
        return participant != null;
    }

    public boolean isError() {
        return errorMessage != null;
    }

    public boolean isDuplicateId() {
        return duplicateId != null && duplicateEmail == null;
    }

    public boolean isDuplicateEmail() {
        return duplicateEmail != null && duplicateId == null;
    }

    public boolean isDuplicateBoth() {
        return duplicateId != null && duplicateEmail != null;
    }
}