package iit.edu.tms.model;

public enum PersonalityType {
    LEADER("Leader"),
    BALANCED("Balanced"),
    THINKER("Thinker"),
    OBSERVER("Observer");

    private final String displayName;

    PersonalityType(String displayName) {
        this.displayName = displayName;
    }

    public static PersonalityType fromString(String name) {
        for (PersonalityType g : values()) {
            if (g.displayName.equalsIgnoreCase(name.trim())) return g;
        }
        throw new IllegalArgumentException("Unknown personality type: " + name);
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
