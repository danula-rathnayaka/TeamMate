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

    // Static method to get enum constant from string value
    public static RemainderPolicy fromString(String name) {
        for (RemainderPolicy policy : values()) {
            if (policy.displayName.equalsIgnoreCase(name.trim())) {
                return policy;
            }
        }
        throw new IllegalArgumentException("Unknown remainder policy: " + name);
    }

    // Getter for displayName
    public String getDisplayName() {
        return displayName;
    }

    // Override toString to return the display name
    @Override
    public String toString() {
        return displayName;
    }
}
