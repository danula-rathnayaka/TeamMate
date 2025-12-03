package iit.edu.tms.util;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;

import java.util.Arrays;
import java.util.stream.Collectors;

public class CSVParticipantParser {

    // Private constructor to prevent instantiation of the utility class
    private CSVParticipantParser() {
    }

    // Parses a CSV row into a Participant object
    public static Participant parse(String[] cols, int lineNumber) throws CSVImportException {
        // Validate column length
        if (cols.length < 8) {
            throw new CSVImportException(String.format("Line %d: Insufficient columns. Expected 8 columns (ID, Name, Email, Game, Skill Level, Role, Personality Score, Personality Type).", lineNumber));
        }

        // Extract and strip each column
        String id = strip(cols[0]);
        String name = strip(cols[1]);
        String email = strip(cols[2]);
        String gameStr = strip(cols[3]);
        String skillStr = strip(cols[4]);
        String roleStr = strip(cols[5]);
        String scoreStr = strip(cols[6]);
        String personalityTypeStr = strip(cols[7]);

        // Validate individual fields using regex patterns
        if (!id.matches(RegexPatterns.PARTICIPANT_ID)) {
            throw new CSVImportException(String.format("Line %d: Invalid participant ID format.", lineNumber));
        }
        if (!name.matches(RegexPatterns.NAME)) {
            throw new CSVImportException(String.format("Line %d: Invalid name format. Name cannot contain numbers or special characters.", lineNumber));
        }
        if (!email.matches(RegexPatterns.EMAIL)) {
            throw new CSVImportException(String.format("Line %d: Invalid email format. Please provide a valid email address.",lineNumber));
        }

        // Parse skill and score as integers, catching any invalid format
        int skill, score;
        try {
            skill = Integer.parseInt(skillStr);
            score = Integer.parseInt(scoreStr);
        } catch (NumberFormatException e) {
            throw new CSVImportException(String.format("Line %d: Invalid numeric values. Skill level and personality score must be valid integers.", lineNumber));
        }

        // Parse game and role types using enums
        GameType game;
        RoleType role;

        try {
            game = GameType.fromString(gameStr);
        } catch (IllegalArgumentException e) {
            String allowedValues = Arrays.stream(GameType.values())
                    .map(GameType::getDisplayName)
                    .collect(Collectors.joining(", "));
            throw new CSVImportException(String.format("Line %d: Invalid game type. Allowed values: %s", lineNumber, allowedValues));
        }

        try {
            role = RoleType.fromString(roleStr);
        } catch (IllegalArgumentException e) {
            String allowedValues = Arrays.stream(RoleType.values())
                    .map(RoleType::getDisplayName)
                    .collect(Collectors.joining(", "));
            throw new CSVImportException(String.format("Line %d: Invalid role type. Allowed values: %s", lineNumber, allowedValues));
        }

        // Handle personality type
        PersonalityType personalityType;
        try {
            personalityType = personalityTypeStr.isEmpty()
                    ? PersonalityType.classify(score)  // Classify based on score if not provided
                    : PersonalityType.fromString(personalityTypeStr);  // Use provided personality type
        } catch (IllegalArgumentException e) {
            String allowedValues = Arrays.stream(PersonalityType.values())
                    .map(PersonalityType::getDisplayName)
                    .collect(Collectors.joining(", "));
            throw new CSVImportException(String.format("Line %d: Invalid personality type. Allowed values: %s", lineNumber, allowedValues));
        }

        // Validate the personality type
        if (personalityType == null) {
            String allowedValues = Arrays.stream(PersonalityType.values())
                    .map(PersonalityType::getDisplayName)
                    .collect(Collectors.joining(", "));
            throw new CSVImportException(String.format("Line %d: Invalid personality type. Allowed values: %s", lineNumber, allowedValues));
        }

        // Return a new Participant object
        return new Participant(id, name, email, game, skill, role, score, personalityType);
    }

    // Helper method to strip extra spaces or quotes from the CSV column value
    private static String strip(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }
}
