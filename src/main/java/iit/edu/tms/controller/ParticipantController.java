package iit.edu.tms.controller;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.ConfigurationException;
import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.service.result.PersonalityResult;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;
import iit.edu.tms.util.RegexPatterns;
import iit.edu.tms.util.SurveyQuestionLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParticipantController {
    // Logger for this controller
    private static final Logger logger = LoggerService.getLogger(ParticipantController.class);
    // Participant Service
    private final ParticipantService service;

    // Constructor injection of ParticipantService
    public ParticipantController(ParticipantService service) {
        this.service = service;
    }

    public void registerParticipant() {
        try {
            System.out.println("==== Participant Registration ====");

            // Ask for participant ID until a valid, unused one is entered
            String id = "";
            while (true) {
                // SQ RP 2.1.1
                id = CLIInputHandler.getValidatedInput("Please enter Participant ID: ", RegexPatterns.PARTICIPANT_ID, "Invalid ID format. Please enter in the format PXXX").toUpperCase();

                // SQ RP 2.1.2 & 2.1.2.2
                if (service.isParticipantIdExist(id)) {
                    // SQ RP 2.1.3
                    System.out.println("The ID already exists. Please enter a new Participant ID.");
                } else break;
            }

            // Get participant name
            // SQ RP 2.1.4 & 2.1.4.1
            String name = CLIInputHandler.getValidatedInput("Please enter Participant Name: ", RegexPatterns.NAME, "Name cannot be empty and must only contain letters and spaces.");

            // Get valid and unique email
            String email = "";
            while (true) {
                // SQ RP 2.1.5 & 2.1.5.1
                email = CLIInputHandler.getValidatedInput("Please enter Participant Email: ", RegexPatterns.EMAIL, "Invalid email. Please enter a valid email that ends with '@university.edu'.");

                // SQ RP 2.1.6 & 2.1.6.2
                if (service.isParticipantEmailExist(email)) {
                    // SQ RP 2.1.7
                    System.out.println("The email already exists. Please enter a new Participant Email.");
                } else break;
            }

            // Select game type, skill level, and role
            // SQ RP 2.1.8 & 2.1.8.1
            String game = CLIInputHandler.getValidatedInput("Please enter Preferred Game: ", ".+", "Game name cannot be empty.").toUpperCase();

            // SQ RP 2.1.9 & 2.1.9.1
            int skillLevel = CLIInputHandler.promptInt("Please enter Skill Level (1-10): ", 1, 10);

            // SQ RP 2.1.10 & 2.1.10.1
            RoleType role = CLIInputHandler.selectEnumType(RoleType.class);

            System.out.println("Please take this quick survey to find your personality.");

            // Process survey and calculate personality result
            // SQ RP 2.1.11 & 2.1.12 & 2.1.12.2 & 2.1.13 & 2.1.13.2
            PersonalityResult personalityResult = service.processSurvey(takePersonalitySurvey(SurveyQuestionLoader.getQuestions()));

            // SQ RP 2.1.14
            Participant participant = new Participant(id, name, email, game, skillLevel, role, personalityResult.score(), personalityResult.type());

            // Save the participant data
            // SQ RP 2.1.15
            service.saveParticipant(participant);

            // SQ RP 2.1.16
            System.out.println("\nParticipant registered successfully:\n" + participant);
            logger.info("Participant registered successfully: " + id);

        } catch (ConfigurationException e) {
            // Handles errors related to survey questions loading
            System.out.println("Configuration error: " + e.getMessage());
            System.out.println("Please ensure survey_questions.yaml is properly configured.");
            logger.log(Level.SEVERE, "Error loading survey questions: " + e.getMessage(), e);
        } catch (InvalidAttributeException e) {
            // Even though unlikely here, this ensures the app won't crash if data breaks validation logic
            System.out.println("Validation error: " + e.getMessage());
            logger.log(Level.SEVERE, "Unexpected Invalid Attribute: " + e.getMessage(), e);
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            System.out.println("\nAn unexpected error occurred. Please try again.");
            System.out.println("If the problem persists, please contact system support.");
            logger.log(Level.SEVERE, "An unexpected error occurred during participant registering.", e);
        }
    }

    public void viewAllParticipants() {
        OrganizerSession session = null;
        try {
            // Create session
            session = new OrganizerSession(); // SQ UPD - 2.1.1 & VAP 2.1.1
        } catch (ConfigurationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            logger.log(Level.SEVERE, "Authentication failed: ", e);
            return;
        }

        // Ask organizer for password
        // SQ VAP - 2.1.2& 2.1.2.1
        String pwd = CLIInputHandler.getValidatedInput("Enter organizer password: ", s -> !s.isBlank(), "Password cannot be empty");

        // Verify password
        boolean loginSuccess = session.login(pwd); // SQ VAP - 2.1.3 & 2.1.3.1

        if (!loginSuccess) {
            System.out.println("Invalid password, access denied."); // SQ VAP - 2.2.4
        } else {
            System.out.println("Success, access granted.");

            // Fetch all participants
            List<Participant> participants = service.getAllParticipants(); // SQ VAP - 2.1.5 & 2.1.5.8

            if (participants.isEmpty()) {
                // SQ VAP - 2.1.6
                System.out.println("\nNo participants found.");
            } else {
                // SQ VAP - 2.1.7
                System.out.println("\n==== Registered Participants ====");

                // Predefined column widths for table formatting
                int pidWidth = 8;
                int nameWidth = 15;
                int persWidth = 12;
                int roleWidth = 12;
                int gameWidth = 12;
                int skillWidth = 5;

                // Total width for border
                int totalWidth = pidWidth + nameWidth + persWidth + roleWidth + gameWidth + skillWidth + 19; // 6 pipes + spaces

                String border = "+" + "-".repeat(totalWidth - 2) + "+";

                // Header
                String header = String.format("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "s |", "PID", "Name", "Personality", "Role", "Game", "Skill");

                System.out.println(border);
                System.out.println(header);
                System.out.println(border);

                // Sort by ID for consistent display
                participants.sort((p1, p2) -> p1.getId().compareTo(p2.getId()));

                for (Participant p : participants) {
                    System.out.printf("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "d |\n", p.getId(), truncate(p.getName(), nameWidth), p.getPersonalityType() != null ? p.getPersonalityType().name() : "N/A", p.getRole().name(), truncate(p.getGame(), gameWidth), p.getSkillLevel());
                }

                System.out.println(border);
            }
            session.logout(); // SQ VAP - 2.1.8
        }
    }

    private String truncate(String str, int width) {
        // Truncate text if longer than column width
        if (str == null) return "";
        if (str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }

    private List<Integer> takePersonalitySurvey(List<String> questions) {
        System.out.println("\nPlease rate the following statements from 1 (Strongly Disagree) to 5 (Strongly Agree).");

        List<Integer> scores = new ArrayList<>();

        // Prompt user for each question and collect responses
        for (String question : questions) {
            int score = Integer.parseInt(CLIInputHandler.getValidatedInput(question + " (1-5): ", "^[1-5]$", "Invalid input. Please enter a number between 1 and 5."));
            scores.add(score);
        }

        return scores;
    }
}
