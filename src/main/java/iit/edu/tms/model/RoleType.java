package iit.edu.tms.model;

public enum RoleType {
    STRATEGIST("Strategist"),
    ATTACKER("Attacker"),
    DEFENDER("Defender"),
    SUPPORTER("Supporter"),
    COORDINATOR("Coordinator");

    private final String displayName;

    RoleType(String displayName) {
        this.displayName = displayName;
    }

    public static RoleType fromString(String name) {
        for (RoleType g : values()) {
            if (g.displayName.equalsIgnoreCase(name.trim())) return g;
        }
        throw new IllegalArgumentException("Unknown role type: " + name);
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
