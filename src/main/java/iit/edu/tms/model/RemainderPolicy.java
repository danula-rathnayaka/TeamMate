package iit.edu.tms.model;

public enum RemainderPolicy {
    // Enum constants with their display names
    AUTO_DISTRIBUTE("Auto Distribute"),
    PROMPT_PER_ITEM("Prompt Per Item"),
    KEEP_UNASSIGNED("Keep Unassigned");

    private final String displayName;

    // Constructor to initialize displayName for each enum constant
    RemainderPolicy(String displayName) {
        this.displayName = displayName;
    }

    // Override toString to return the display name
    @Override
    public String toString() {
        return displayName;
    }
}
