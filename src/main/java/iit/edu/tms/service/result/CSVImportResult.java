package iit.edu.tms.service.result;

import iit.edu.tms.model.Participant;

import java.util.List;

public record CSVImportResult(
        List<Participant> successParticipants,
        List<String> errorIds,
        List<String> duplicateIds,
        List<String> duplicateEmails
) {
    // Returns the count of successful imports
    public int successCount() {
        return successParticipants.size();
    }

    // Returns the count of errors
    public int errorCount() {
        return errorIds.size();
    }

    // Returns the count of duplicate IDs
    public int duplicateIdCount() {
        return duplicateIds.size();
    }

    // Returns the count of duplicate emails
    public int duplicateEmailCount() {
        return duplicateEmails.size();
    }

    // Generates a formatted string summary of import results
    @Override
    public String toString() {
        return """
                Success: %d
                Duplicate IDs: %s
                Duplicate Emails: %s
                Errors: %s """.formatted(
                successCount(),
                duplicateIdCount()==0? "0" : duplicateIdCount() + " -> " + duplicateIds,
                duplicateEmailCount()==0? "0" : duplicateEmailCount() + " -> " + duplicateEmails,
                errorCount()==0? "0" : errorCount() + " -> " + errorIds
        );
    }
}
