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
                Duplicate IDs: %s
                Duplicate Emails: %s
                Errors: %s
                """.formatted(
                successCount(),
                duplicateIdCount()==0? "0" : duplicateIdCount() + " -> " + duplicateIds,
                duplicateEmailCount()==0? "0" : duplicateEmailCount() + " -> " + duplicateEmails,
                errorCount()==0? "0" : errorCount() + " -> " + errorIds
        );
    }
}
