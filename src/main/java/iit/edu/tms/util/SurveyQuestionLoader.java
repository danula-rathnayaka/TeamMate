package iit.edu.tms.util;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SurveyQuestionLoader {

    private SurveyQuestionLoader() {
    }

    public static List<String> loadQuestions() {
        List<String> questions = null;

        try {
            Yaml yaml = new Yaml();

            InputStream inputStream = SurveyQuestionLoader.class.getClassLoader().getResourceAsStream("survey_questions.yaml");

            if (inputStream == null) {
                System.out.println("File not found in classpath!");
                return new ArrayList<>();
            }

            Map<String, Object> data = yaml.load(inputStream);

            Object listObj = data.get("personalitySurvey");
            if (listObj instanceof List<?>) {
                questions = ((List<?>) listObj).stream()
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .toList();
            } else throw new IllegalArgumentException("Invalid YAML structure for personalitySurvey");


        } catch (Exception e) {
            e.printStackTrace();
        }

        return questions;
    }
}

// TODO: Add file handling custom errors
