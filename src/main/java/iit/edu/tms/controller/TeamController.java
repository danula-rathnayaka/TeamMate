package iit.edu.tms.controller;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.ConfigurationException;
import iit.edu.tms.exception.TeamFormationException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.result.FormationOptionsResult;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.ValidationResult;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TeamController {
    // Logger for this controller
    private static final Logger logger = LoggerService.getLogger(TeamController.class);
    // Team Service
    private final TeamService service;

    // Constructor to inject the TeamService dependency
    public TeamController(TeamService service) {
        this.service = service;
    }

    // Method to prompt user for the team size
    public void formTeams() {
        System.out.println("=== Participant Team Formation ===");

        // Load admin config and create session
        OrganizerSession session = null;
        try {
            session = new OrganizerSession(); // SQ ITF 2.1.1
        } catch (ConfigurationException e) {
            System.out.println("Authentication configuration error: " + e.getMessage());
            System.out.println("Please ensure config.yaml is properly configured.");
            logger.log(Level.SEVERE, "Authentication configuration error: ", e);
            return;
        }

        // Ask for organizer password
        // SQ ITF 2.1.2 & 2.1.2.1
        String pwd = CLIInputHandler.getValidatedInput("Enter organizer password: ", s -> !s.isBlank(), "Password cannot be empty");

        // Validate password
        // SQ ITF 2.1.3 & 2.1.3.1
        if (!session.login(pwd)) {
            // SQ ITF 2.14
            System.out.println("Invalid password, access denied.");
        } else {
            System.out.println("Success, access granted.");

            // Prompt user to input the team size, ensuring the input is valid (positive integer)
            // SQ ITF 2.1.5 & 2.1.5.1
            Integer teamSizeInput = Integer.parseInt(CLIInputHandler.getValidatedInput("Please enter the team size (minimum 1): ", "^[1-9]\\d*$",  // Regex to validate positive integer input
                    "Invalid input. Please enter a positive number greater than 0."));

            // Call method to handle team formation process
            // SQ ITF 2.1.6
            handleTeamFormation(teamSizeInput, session);

            // End organizer session
            session.logout();
        }
    }

    // Method to handle the team formation logic
    private void handleTeamFormation(Integer teamSize, OrganizerSession session) {
        try {
            // Call the service to form teams and get the result
            // SQ ITF 2.1.7
            ValidationResult report = service.validateDataset(teamSize);
            report.print();

            // Ask user how to proceed based on validation outcome
            FormationOptionsResult opts = service.askUserForFormationOptions(report);
            if (!opts.isProceed()) {
                System.out.println("User chose to abort formation.");
                return;
            }

            // Form teams according to chosen options
            TeamFormationResult teamFormationResult = service.formTeams(report, opts, session);

            // Ask to display formed teams
            String viewTeamsInput = CLIInputHandler.getValidatedInput("\nDo you want view the formed teams? (yes/no): ", "^(?i)(y|n|yes|no)$", "Invalid input. Please type 'y', 'n', 'yes', or 'no'.");

            if (viewTeamsInput.equalsIgnoreCase("y") || viewTeamsInput.equalsIgnoreCase("yes")) {
                for (Team t : teamFormationResult.teams()) {
                    System.out.println(t.toString());
                }
            }

            // Show participants who could not be assigned to teams
            if (!teamFormationResult.remainderList().isEmpty()) {
                System.out.println("\nUnassigned participants: " + teamFormationResult.remainderList().size());
                for (Participant r : teamFormationResult.remainderList()) System.out.println(r + "\n");
            }

            String saveCSVInput = CLIInputHandler.getValidatedInput("\nDo you want to save the teams as CSV? (yes/no): ", "^(?i)(y|n|yes|no)$", "Invalid input. Please type 'y', 'n', 'yes', or 'no'.");

            // Ask if user wants to save teams to CSV
            if (saveCSVInput.equalsIgnoreCase("y") || saveCSVInput.equalsIgnoreCase("yes")) {
                // Generate timestamped file name
                String fileName = String.format("teams_%s_size%d.csv", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")), teamSize);

                // Save teams and get file location
                String path = service.saveTeamsToCSV(teamFormationResult.teams(), teamFormationResult.remainderList(), fileName);
                System.out.println("Teams successfully saved at: '" + path + "'");
            }

        } catch (TeamFormationException e) {
            // If Team Formation fails, handle the exception
            System.out.println("\nError: " + e.getMessage());
            System.out.println("\nPlease verify your participant data and try again.");
            logger.info("Team formation failed: " + e.getMessage());
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            System.out.println("\nAn unexpected error occurred. Please try again.");
            System.out.println("If the problem persists, please contact system support.");
            logger.log(Level.SEVERE, "An unexpected error occurred during team formation", e);
        }
    }
}