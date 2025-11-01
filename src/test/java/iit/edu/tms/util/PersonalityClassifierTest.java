package iit.edu.tms.util;

import iit.edu.tms.model.PersonalityType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonalityClassifierTest {

    @Test
    void testClassify_Leader() {
        assertEquals(PersonalityType.LEADER, PersonalityClassifier.classify(95));
        assertEquals(PersonalityType.LEADER, PersonalityClassifier.classify(90));
    }

    @Test
    void testClassify_Balanced() {
        assertEquals(PersonalityType.BALANCED, PersonalityClassifier.classify(89));
        assertEquals(PersonalityType.BALANCED, PersonalityClassifier.classify(70));
    }

    @Test
    void testClassify_Thinker() {
        assertEquals(PersonalityType.THINKER, PersonalityClassifier.classify(69));
        assertEquals(PersonalityType.THINKER, PersonalityClassifier.classify(50));
    }

    @Test
    void testClassify_Observer() {
        assertEquals(PersonalityType.OBSERVER, PersonalityClassifier.classify(49));
        assertEquals(PersonalityType.OBSERVER, PersonalityClassifier.classify(0));
    }

    @Test
    void testClassify_BoundaryValues() {
        // Edge cases
        assertEquals(PersonalityType.LEADER, PersonalityClassifier.classify(90));
        assertEquals(PersonalityType.BALANCED, PersonalityClassifier.classify(70));
        assertEquals(PersonalityType.THINKER, PersonalityClassifier.classify(50));
        assertEquals(PersonalityType.OBSERVER, PersonalityClassifier.classify(0));
    }
}
