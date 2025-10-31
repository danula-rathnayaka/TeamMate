package iit.edu.tms.util;

public final class RegexPatterns {

    public static final String PARTICIPANT_ID = "[Pp]\\d{3,}";
    public static final String NAME = "^[A-Za-z\\s]+$";
    public static final String EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String SKILL_LEVEL = "^[1-9]$|^10$";

    private RegexPatterns() {
    }
}
