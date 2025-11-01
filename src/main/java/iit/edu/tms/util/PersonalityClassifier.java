package iit.edu.tms.util;

import iit.edu.tms.model.PersonalityType;

public final class PersonalityClassifier {

    private PersonalityClassifier() {
    }

    public static PersonalityType classify(double score) {
        if (score >= 90) {
            return PersonalityType.LEADER;
        } else if (score >= 70) {
            return PersonalityType.BALANCED;
        } else if (score >= 50) {
            return PersonalityType.THINKER;
        } else {
            return PersonalityType.OBSERVER;
        }
    }
}