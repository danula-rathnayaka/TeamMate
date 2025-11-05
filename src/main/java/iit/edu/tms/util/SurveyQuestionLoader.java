package iit.edu.tms.util;

import iit.edu.tms.exception.SurveyLoadingException;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SurveyQuestionLoader {

    private static final Logger logger = LoggerService.getLogger(SurveyQuestionLoader.class);

    // Private constructor to prevent instantiation
    private SurveyQuestionLoader() {
    }

    public static List<String> loadQuestions() throws SurveyLoadingException {
        List<String> questions = new ArrayList<>();

        try (InputStream inputStream = SurveyQuestionLoader.class
                .getClassLoader()
                .getResourceAsStream("survey_questions.yaml")) {

            // Check if YAML file is found
            if (inputStream == null) {
                throw new SurveyLoadingException("Survey YAML file not found in classpath!");
            }

            // Parse YAML to a Map
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);

            // Check if 'data' is valid
            if (data == null || data.isEmpty()) {
                throw new SurveyLoadingException("YAML file is empty or content could not be parsed.");
            }

            Object listObj = data.get("personalitySurvey");  // Get the 'personalitySurvey' key

            // Check if 'personalitySurvey' is a valid list
            if (listObj == null || !(listObj instanceof List<?>)) {
                throw new SurveyLoadingException("Invalid YAML structure for 'personalitySurvey'. Expected a list of strings.");
            }

            // Add valid questions to the list
            for (Object obj : (List<?>) listObj) {
                if (obj instanceof String) {
                    questions.add((String) obj);
                }
            }

            // If no questions, throw an exception
            if (questions.isEmpty()) {
                throw new SurveyLoadingException("No valid questions found in 'personalitySurvey'.");
            }

            logger.log(Level.INFO, "Loaded {0} survey questions successfully.", questions.size());

        } catch (SurveyLoadingException e) {
            throw e;
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            throw new SurveyLoadingException("An unexpected error occurred while loading survey questions.", e);
        }

        return questions;  // Return the list of questions
    }
}
