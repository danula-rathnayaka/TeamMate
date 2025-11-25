package iit.edu.tms.service.result;

import iit.edu.tms.model.Participant;

import java.util.List;

public record CSVImportResult(
        List<Participant> successParticipants,
        List<String> errorIds,
        List<String> duplicateIds,
        List<String> duplicateEmails
) {

    public int successCount() {
        return successParticipants.size();
    }

    public int errorCount() {
        return errorIds.size();
    }

    public int duplicateIdCount() {
        return duplicateIds.size();
    }

    public int duplicateEmailCount() {
        return duplicateEmails.size();
    }

    @Override
    public String toString() {
        return """
                Success: %d
                Duplicate IDs: %d -> %s
                Duplicate Emails: %d -> %s
                Errors: %d -> %s
                """.formatted(
                successCount(), duplicateIdCount(), duplicateIds,
                duplicateEmailCount(), duplicateEmails,
                errorCount(), errorIds
        );
    }
}
