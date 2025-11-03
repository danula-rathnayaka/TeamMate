package iit.edu.tms.util;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.exception.CSVValidationException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;

public class CSVParticipantParser {
    private CSVParticipantParser() {
    }

    public static Participant parse(String[] cols, int lineNumber) throws CSVImportException {
        if (cols.length < 8) throw new CSVValidationException("Line " + lineNumber + ": insufficient columns");

        String id = strip(cols[0]);
        String name = strip(cols[1]);
        String email = strip(cols[2]);
        String gameStr = strip(cols[3]);
        String skillStr = strip(cols[4]);
        String roleStr = strip(cols[5]);
        String scoreStr = strip(cols[6]);
        String personalityTypeStr = strip(cols[7]);

        if (!id.matches(RegexPatterns.PARTICIPANT_ID))
            throw new CSVImportException("Line " + lineNumber + ": invalid ID format");
        if (!name.matches(RegexPatterns.NAME))
            throw new CSVImportException("Line " + lineNumber + ": invalid name format");
        if (!email.matches(RegexPatterns.EMAIL))
            throw new CSVImportException("Line " + lineNumber + ": invalid email format");

        int skill, score;
        try {
            skill = Integer.parseInt(skillStr);
            score = Integer.parseInt(scoreStr);
        } catch (NumberFormatException e) {
            throw new CSVImportException("Line " + lineNumber + ": invalid numeric values");
        }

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

        PersonalityType personalityType = personalityTypeStr.isEmpty()
                ? PersonalityClassifier.classify(score)
                : PersonalityType.fromString(personalityTypeStr);
        if (personalityType == null) throw new CSVImportException("Line " + lineNumber + ": invalid personality type");

        return new Participant(id, name, email, game, skill, role, score, personalityType);
    }

    private static String strip(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }
}
