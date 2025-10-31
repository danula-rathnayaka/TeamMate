package iit.edu.tms.model;

public enum GameType {
    CHESS("Chess"),
    FIFA("FIFA"),
    BASKETBALL("Basketball"),
    CSGO("CS:GO"),
    DOTA2("Dota 2"),
    VALORANT("Valorant");

    private final String displayName;

    GameType(String displayName) {
        this.displayName = displayName;
    }

    public static GameType fromString(String name) {
        for (GameType g : values()) {
            if (g.displayName.equalsIgnoreCase(name.trim())) return g;
        }
        throw new IllegalArgumentException("Unknown game type: " + name);
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
