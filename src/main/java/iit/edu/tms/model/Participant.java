package iit.edu.tms.model;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.util.RegexPatterns;

public class Participant {
    // Participant attributes
    private String id;
    private String name;
    private String email;
    private GameType game;
    private int skillLevel;
    private RoleType role;
    private int personalityScore;
    private PersonalityType personalityType;

    // Constructor to initialize participant's attributes
    public Participant(String id, String name, String email, GameType game, int skillLevel, RoleType role, int personalityScore, PersonalityType personalityType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.game = game;
        this.skillLevel = skillLevel;
        this.role = role;
        this.personalityScore = personalityScore;
        this.personalityType = personalityType;
    }

    // Getter and setter methods with validation logic

    public String getId() {
        return id;
    }

    public void setId(String id) {
        // Validate participant ID format (must be "PXXX")
        if (id != null && id.matches(RegexPatterns.PARTICIPANT_ID)) {
            this.id = id;
        } else {
            throw new InvalidAttributeException("ID must be in the format PXXX where X is a digit.");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        // Validate name (cannot be empty and must not contain numbers)
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidAttributeException("Name cannot be empty.");
        }
        if (!name.matches(RegexPatterns.NAME)) {
            throw new InvalidAttributeException("Name cannot contain numbers.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        // Validate email format using regex
        if (email != null && email.matches(RegexPatterns.EMAIL)) {
            this.email = email;
        } else {
            throw new InvalidAttributeException("Email must be in a valid format.");
        }
    }

    public GameType getGame() {
        return game;
    }

    public void setGame(GameType game) {
        this.game = game;
    }

    public int getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(int skillLevel) {
        // Skill level must be between 1 and 10
        if (skillLevel < 1 || skillLevel > 10) {
            throw new InvalidAttributeException("Skill level must be between 1 and 10.");
        }
        this.skillLevel = skillLevel;
    }

    public RoleType getRole() {
        return role;
    }

    public void setRole(RoleType role) {
        this.role = role;
    }

    public int getPersonalityScore() {
        return personalityScore;
    }

    public void setPersonalityScore(int personalityScore) {
        // Personality score must be between 20 and 100
        if (personalityScore < 20 || personalityScore > 100) {
            throw new InvalidAttributeException("Personality score must be between 20 and 100.");
        }
        this.personalityScore = personalityScore;
    }

    public PersonalityType getPersonalityType() {
        return personalityType;
    }

    public void setPersonalityType(PersonalityType personalityType) {
        this.personalityType = personalityType;
    }

    // Override toString method to provide a formatted string of participant details
    @Override
    public String toString() {
        // Column widths
        int pidWidth = 8;
        int nameWidth = 15;
        int persTypeWidth = 12;
        int roleWidth = 12;
        int gameWidth = 12;
        int skillWidth = 5;

        // Total table width calculation
        int totalWidth = pidWidth + nameWidth + persTypeWidth + roleWidth + gameWidth + skillWidth + 19;

        // Top border
        return "+" + "-".repeat(totalWidth - 2) + "+\n" + String.format("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persTypeWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "s |\n", "PID", "Name", "Personality", "Role", "Game", "Skill") + "+" + "-".repeat(totalWidth - 2) + "+\n" + String.format("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persTypeWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "d |\n", id, name, personalityType != null ? personalityType.name() : "N/A", role != null ? role.name() : "N/A", game != null ? game.name() : "N/A", skillLevel) + "+" + "-".repeat(totalWidth - 2) + "+";
    }
}
