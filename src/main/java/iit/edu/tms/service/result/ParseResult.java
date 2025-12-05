package iit.edu.tms.service.result;

import iit.edu.tms.model.Participant;

public record ParseResult(
        Participant participant,
        String errorMessage,
        String duplicateId,
        String duplicateEmail,
        int lineNumber
) {
    // Factory method for successful parse
    public static ParseResult success(Participant p, int lineNumber) {
        return new ParseResult(p, null, null, null, lineNumber);
    }

    // Factory method for duplicate ID
    public static ParseResult duplicateId(String id, int lineNumber) {
        return new ParseResult(null, null, id, null, lineNumber);
    }

    // Factory method for duplicate email
    public static ParseResult duplicateEmail(String email, int lineNumber) {
        return new ParseResult(null, null, null, email, lineNumber);
    }

    // Factory method for both duplicate ID and email
    public static ParseResult duplicateBoth(String id, String email, int lineNumber) {
        return new ParseResult(null, null, id, email, lineNumber);
    }

    // Factory method for generic parsing error
    public static ParseResult error(String errorMessage, int lineNumber) {
        return new ParseResult(null, errorMessage, null, null, lineNumber);
    }

    // Returns true if parse was successful
    public boolean isSuccess() {
        return participant != null;
    }

    // Returns true if parse resulted in an error
    public boolean isError() {
        return errorMessage != null;
    }

    // Returns true if only duplicate ID detected
    public boolean isDuplicateId() {
        return duplicateId != null && duplicateEmail == null;
    }

    // Returns true if only duplicate email detected
    public boolean isDuplicateEmail() {
        return duplicateEmail != null && duplicateId == null;
    }

    // Returns true if both ID and email duplicates detected
    public boolean isDuplicateBoth() {
        return duplicateId != null && duplicateEmail != null;
    }
}