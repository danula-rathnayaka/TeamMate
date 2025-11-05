package iit.edu.tms.util;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.exception.CSVValidationException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;

public class CSVParticipantParser {

    // Private constructor to prevent instantiation of the utility class
    private CSVParticipantParser() {
    }

    // Parses a CSV row into a Participant object
    public static Participant parse(String[] cols, int lineNumber) throws CSVImportException {
        // Validate column length
        if (cols.length < 8) throw new CSVValidationException("Line " + lineNumber + ": insufficient columns");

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
        if (!id.matches(RegexPatterns.PARTICIPANT_ID))
            throw new CSVImportException("Line " + lineNumber + ": invalid ID format");
        if (!name.matches(RegexPatterns.NAME))
            throw new CSVImportException("Line " + lineNumber + ": invalid name format");
        if (!email.matches(RegexPatterns.EMAIL))
            throw new CSVImportException("Line " + lineNumber + ": invalid email format");

        // Parse skill and score as integers, catching any invalid format
        int skill, score;
        try {
            skill = Integer.parseInt(skillStr);
            score = Integer.parseInt(scoreStr);
        } catch (NumberFormatException e) {
            throw new CSVImportException("Line " + lineNumber + ": invalid numeric values");
        }

        // Parse game and role types using enums
        GameType game;
        RoleType role;

        try {
            game = GameType.fromString(gameStr);
        } catch (IllegalArgumentException e) {
            throw new CSVImportException("Line " + lineNumber + ": invalid game type");
        }

        try {
            role = RoleType.fromString(roleStr);
        } catch (IllegalArgumentException e) {
            throw new CSVImportException("Line " + lineNumber + ": invalid role type");
        }

        // Handle personality type
        PersonalityType personalityType = personalityTypeStr.isEmpty()
                ? PersonalityClassifier.classify(score)  // Classify based on score if not provided
                : PersonalityType.fromString(personalityTypeStr);  // Use provided personality type

        // Validate the personality type
        if (personalityType == null)
            throw new CSVImportException("Line " + lineNumber + ": invalid personality type");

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
