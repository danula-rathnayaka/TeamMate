package iit.edu.tms.model;

import iit.edu.tms.exception.InvalidAttributeException;

public class Participant {
    private String id;
    private String name;
    private String email;
    private GameType game;
    private int skillLevel;
    private RoleType role;
    private int personalityScore;
    private PersonalityType personalityType;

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

    public Participant(String id, String name, String email, GameType game, int skillLevel, RoleType role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.game = game;
        this.skillLevel = skillLevel;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && id.matches("P\\d{3,}")) {
            this.id = id;
        } else {
            throw new InvalidAttributeException("ID must be in the format PXXX where X is a digit.");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidAttributeException("Name cannot be empty.");
        }

        if (!name.matches("^[A-Za-z\\s]+$")) {
            throw new InvalidAttributeException("Name cannot contain numbers.");
        }

        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (email != null && email.matches(emailRegex)) {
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
        if (skillLevel < 1 || skillLevel > 10)
            throw new InvalidAttributeException("Skill level must be between 1 and 10.");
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
        if (personalityScore < 20 || personalityScore > 100)
            throw new InvalidAttributeException("Personality score must be between 20 and 100.");
        this.personalityScore = personalityScore;
    }

    public PersonalityType getPersonalityType() {
        return personalityType;
    }

    public void setPersonalityType(PersonalityType personalityType) {
        this.personalityType = personalityType;
    }
}
