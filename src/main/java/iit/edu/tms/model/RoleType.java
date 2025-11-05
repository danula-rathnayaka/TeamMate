package iit.edu.tms.model;

public enum RoleType {
    // Enum constants representing different player roles in a game
    STRATEGIST("Strategist"),
    ATTACKER("Attacker"),
    DEFENDER("Defender"),
    SUPPORTER("Supporter"),
    COORDINATOR("Coordinator");

    private final String displayName;

    // Constructor to initialize the display name for each enum constant
    RoleType(String displayName) {
        this.displayName = displayName;
    }

    // Method to get the corresponding enum constant from a string (case-insensitive)
    public static RoleType fromString(String name) {
        for (RoleType r : values()) {
            if (r.displayName.equalsIgnoreCase(name.trim())) return r;
        }
        // Throw exception if an unknown role type is provided
        throw new IllegalArgumentException("Unknown role type: " + name);
    }

    // Getter to retrieve the display name of the role type
    public String getDisplayName() {
        return displayName;
    }

    // Override toString to return the display name of the role
    @Override
    public String toString() {
        return displayName;
    }
}
