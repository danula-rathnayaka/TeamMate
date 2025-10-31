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

    private SurveyQuestionLoader() {
    }

    public static List<String> loadQuestions() throws SurveyLoadingException {
        try (InputStream inputStream = SurveyQuestionLoader.class
                .getClassLoader()
                .getResourceAsStream("survey_questions.yaml")) {

            if (inputStream == null) {
                String msg = "Survey YAML file not found in classpath!";
                logger.severe(msg);
                throw new SurveyLoadingException(msg);
            }

            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);
            Object listObj = data.get("personalitySurvey");

            if (!(listObj instanceof List<?>)) {
                String msg = "Invalid YAML structure for 'personalitySurvey'. Expected a list of strings.";
                logger.severe(msg);
                throw new SurveyLoadingException(msg);
            }

            List<String> questions = new ArrayList<>();
            for (Object obj : (List<?>) listObj) {
                if (obj instanceof String string) {
                    questions.add(string);
                }
            }

            if (questions.isEmpty()) {
                String msg = "No valid questions found in 'personalitySurvey'.";
                logger.severe(msg);
                throw new SurveyLoadingException(msg);
            }

            logger.log(Level.INFO, "Loaded {0} survey questions successfully.", questions.size());
            return questions;

        } catch (SurveyLoadingException e) {
            throw e;
        } catch (Exception e) {
            String msg = "Unexpected error while loading survey questions.";
            logger.severe(msg);
            throw new SurveyLoadingException(msg, e);
        }
    }
}