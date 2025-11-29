package iit.edu.tms.model;

public enum PersonalityType {
    // Enum constants representing different personality types
    LEADER("Leader", 1), THINKER("Thinker", 2), BALANCED("Balanced", 3), OBSERVER("Observer", 4);
    private final String displayName;
    private final int priority;

    // Constructor to initialize the display name for the enum constant
    PersonalityType(String displayName, int priority) {
        this.displayName = displayName;
        this.priority = priority;
    }

    public static PersonalityType classify(double score) {
        if (score >= 90) {
            return PersonalityType.LEADER;  // 90 <= score <= 100 (Leader)
        } else if (score >= 70) {
            return PersonalityType.BALANCED;  // 70 <= score < 90 (Balanced)
        } else if (score >= 50) {
            return PersonalityType.THINKER;  // 50 <= score < 70 (Thinker)
        } else {
            return PersonalityType.OBSERVER;  // 0 <= score < 50 (Observer)
        }
    }

    // Method to get the enum constant based on a string input (case-insensitive)
    public static PersonalityType fromString(String name) {
        for (PersonalityType p : values()) {
            if (p.displayName.equalsIgnoreCase(name.trim())) return p;
        }
        // Throw exception if an unknown personality type is provided
        throw new IllegalArgumentException("Unknown personality type: " + name);
    }

    public int getPriority() {
        return priority;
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
