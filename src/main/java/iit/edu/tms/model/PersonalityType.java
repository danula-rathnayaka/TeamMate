package iit.edu.tms.model;

public enum PersonalityType {
    // Enum constants representing different personality types
    LEADER("Leader"),
    BALANCED("Balanced"),
    THINKER("Thinker"),
    OBSERVER("Observer");

    private final String displayName;

    // Constructor to initialize the display name for the enum constant
    PersonalityType(String displayName) {
        this.displayName = displayName;
    }

    // Method to get the enum constant based on a string input (case-insensitive)
    public static PersonalityType fromString(String name) {
        for (PersonalityType p : values()) {
            if (p.displayName.equalsIgnoreCase(name.trim())) return p;
        }
        // Throw exception if an unknown personality type is provided
        throw new IllegalArgumentException("Unknown personality type: " + name);
    }

    // Getter for the display name of the personality type
    public String getDisplayName() {
        return displayName;
    }

    // Override toString to return the display name of the personality type
    @Override
    public String toString() {
        return displayName;
    }
}
