package iit.edu.tms.util;

import iit.edu.tms.model.PersonalityType;

// Utility class for classifying participants based on their personality score
public final class PersonalityClassifier {

    // Private constructor to prevent instantiation
    private PersonalityClassifier() {
    }

    public static PersonalityType classify(double score) {
        if (score >= 90) {
            return PersonalityType.LEADER;  // 90 <= score <= 100 (Leader)
        } else if (score >= 70) {
            return PersonalityType.BALANCED;  // 70 <= score < 90 (Balanced)
        } else if (score >= 50) {
            return PersonalityType.THINKER;  // 50 <= score < 70 (Thinker)
        } else {
            return PersonalityType.OBSERVER;  // 0 <= score < 50 (Observer)
        }
    }
}
