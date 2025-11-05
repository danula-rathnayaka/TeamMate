package iit.edu.tms.model;

public enum GameType {
    // Enum constants with their display names
    CHESS("Chess"),
    FIFA("FIFA"),
    BASKETBALL("Basketball"),
    CSGO("CS:GO"),
    DOTA2("Dota 2"),
    VALORANT("Valorant");

    private final String displayName;

    // Constructor to initialize displayName for each enum constant
    GameType(String displayName) {
        this.displayName = displayName;
    }

    // Static method to get enum constant from string value
    public static GameType fromString(String name) {
        for (GameType g : values()) {
            if (g.displayName.equalsIgnoreCase(name.trim())) return g;
        }
        throw new IllegalArgumentException("Unknown game type: " + name);
    }

    // Getter for displayName
    public String getDisplayName() {
        return displayName;
    }

    // Override toString to return the display name of the game
    @Override
    public String toString() {
        return displayName;
    }
}
