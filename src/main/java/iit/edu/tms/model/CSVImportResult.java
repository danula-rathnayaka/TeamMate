package iit.edu.tms.model;

import java.util.ArrayList;
import java.util.List;

public class CSVImportResult {
    // Private attributes to store counts and lists of IDs and emails
    private final int successCount;
    private final int errorCount;
    private final int duplicateIdCount;
    private final int duplicateEmailCount;

    private final List<String> successfulIds;
    private final List<String> errorIds;
    private final List<String> duplicateIds;
    private final List<String> duplicateEmails;

    // All args constructor to initialize the lists and calculate counts
    public CSVImportResult(List<String> successfulIds, List<String> errorIds,
                           List<String> duplicateIds, List<String> duplicateEmails) {
        this.successfulIds = successfulIds != null ? successfulIds : new ArrayList<>();
        this.errorIds = errorIds != null ? errorIds : new ArrayList<>();
        this.duplicateIds = duplicateIds != null ? duplicateIds : new ArrayList<>();
        this.duplicateEmails = duplicateEmails != null ? duplicateEmails : new ArrayList<>();
        this.successCount = this.successfulIds.size();
        this.errorCount = this.errorIds.size();
        this.duplicateIdCount = this.duplicateIds.size();
        this.duplicateEmailCount = this.duplicateEmails.size();
    }

    // Getters for all fields
    public int getSuccessCount() {
        return successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public int getDuplicateIdCount() {
        return duplicateIdCount;
    }

    public int getDuplicateEmailCount() {
        return duplicateEmailCount;
    }

    public List<String> getSuccessfulIds() {
        return successfulIds;
    }

    public List<String> getErrorIds() {
        return errorIds;
    }

    public List<String> getDuplicateIds() {
        return duplicateIds;
    }

    public List<String> getDuplicateEmails() {
        return duplicateEmails;
    }

    // Override toString to display results in a readable format
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Success: ").append(successCount).append("\n");
        sb.append("Duplicate IDs: ").append(duplicateIdCount);
        if (!duplicateIds.isEmpty()) sb.append(" -> ").append(duplicateIds);
        sb.append("\n");
        sb.append("Duplicate Emails: ").append(duplicateEmailCount);
        if (!duplicateEmails.isEmpty()) sb.append(" -> ").append(duplicateEmails);
        sb.append("\n");
        sb.append("Errors: ").append(errorCount);
        if (!errorIds.isEmpty()) sb.append(" -> ").append(errorIds);
        sb.append("\n");
        return sb.toString();
    }
}
