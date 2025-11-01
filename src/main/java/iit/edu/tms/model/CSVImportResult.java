package iit.edu.tms.model;

import java.util.ArrayList;
import java.util.List;

public class CSVImportResult {
    private final int successCount;
    private final int errorCount;
    private final int alreadyExistsCount;

    private final List<String> successfulIds;
    private final List<String> errorIds;
    private final List<String> alreadyExistsIds;

    public CSVImportResult(List<String> successfulIds, List<String> errorIds, List<String> alreadyExistsIds) {
        this.successfulIds = successfulIds != null ? successfulIds : new ArrayList<>();
        this.errorIds = errorIds != null ? errorIds : new ArrayList<>();
        this.alreadyExistsIds = alreadyExistsIds != null ? alreadyExistsIds : new ArrayList<>();
        this.successCount = this.successfulIds.size();
        this.errorCount = this.errorIds.size();
        this.alreadyExistsCount = this.alreadyExistsIds.size();
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public int getAlreadyExistsCount() {
        return alreadyExistsCount;
    }

    public List<String> getSuccessfulIds() {
        return successfulIds;
    }

    public List<String> getErrorIds() {
        return errorIds;
    }

    public List<String> getAlreadyExistsIds() {
        return alreadyExistsIds;
    }

    @Override
    public String toString() {
        return "Success: " + successCount +
                "\nDuplicates: " + alreadyExistsCount +
                (alreadyExistsIds.isEmpty() ? "" : " -> " + alreadyExistsIds) +
                "\nErrors: " + errorCount +
                (errorIds.isEmpty() ? "" : " -> " + errorIds);
    }
}
