package iit.edu.tms.util;

public final class RegexPatterns {

    // Regex pattern for Participant ID (starts with "P" or "p" followed by 3 or more digits)
    public static final String PARTICIPANT_ID = "[Pp]\\d{3,}";

    // Regex pattern for Name (allows letters, digits, underscores, and spaces)
    public static final String NAME = "^[A-Za-z0-9_\\s]+$";

    // Regex pattern for Email (letters, numbers, and allowed special characters)
    public static final String EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    // Private constructor to prevent instantiation
    private RegexPatterns() {
    }
}
