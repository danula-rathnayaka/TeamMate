package iit.edu.tms.util;

import iit.edu.tms.exception.SurveyLoadingException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SurveyQuestionLoaderTest {
    @Test
    void testLoadQuestions_Success() throws SurveyLoadingException {
        List<String> questions = SurveyQuestionLoader.loadQuestions();
        assertNotNull(questions);
        assertEquals(5, questions.size());
    }
}
