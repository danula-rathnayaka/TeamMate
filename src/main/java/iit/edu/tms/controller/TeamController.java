package iit.edu.tms.controller;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.FormationOptions;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.ValidationResult;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TeamController {
    private static final Logger logger = LoggerService.getLogger(TeamController.class);
    private final TeamService service;

    // Constructor to inject the TeamService dependency
    public TeamController(TeamService service) {
        this.service = service;
    }

    // Method to prompt user for the team size
    public void formTeams() {
        System.out.println("=== Participant Team Formation ===");

        OrganizerSession session = new OrganizerSession();

        String pwd = CLIInputHandler.getValidatedInput("Enter organizer password: ", s -> !s.isBlank(), "Password cannot be empty");

        if (!session.login(pwd)) {
            System.out.println("Invalid password, access denied.");
            return;
        }

        System.out.println("Success, access granted.");

        // Prompt user to input the team size, ensuring the input is valid (positive integer)
        Integer teamSizeInput = Integer.parseInt(CLIInputHandler.getValidatedInput("Please enter the team size (minimum 1): ", "^[1-9]\\d*$",  // Regex to validate positive integer input
                "Invalid input. Please enter a positive number greater than 0."));

        // Call method to handle team formation process
        handleTeamFormation(teamSizeInput, session);

        session.logout();
    }

    // Method to handle the team formation logic
    private void handleTeamFormation(Integer teamSize, OrganizerSession session) {
        try {
            // Call the service to form teams and get the result
            ValidationResult report = service.validateDataset(teamSize);
            report.print();

            FormationOptions opts = service.askUserForFormationOptions(report);
            if (!opts.isProceed()) {
                System.out.println("User chose to abort formation.");
                return;
            }

            int maxSameGamePerTeam = service.computeGameCap(report, teamSize, opts);

            TeamFormationResult teamFormationResult = service.formTeams(teamSize, report, opts, maxSameGamePerTeam, session);

            List<Team> teams = service.optimizeTeamSkillBalance(teamFormationResult.teams(), teamSize, maxSameGamePerTeam, 100, 1.5, 4);

            String viewTeamsInput = CLIInputHandler.getValidatedInput("\nDo you want view the formed teams? (yes/no): ", "^(?i)(y|n|yes|no)$", "Invalid input. Please type 'y', 'n', 'yes', or 'no'.");

            if (viewTeamsInput.equalsIgnoreCase("y") || viewTeamsInput.equalsIgnoreCase("yes")) {
                // TODO
                for (Team t : teams) {
                    System.out.println("\n---------------------------- FORMED TEAMS --------------------------------\n");
                    System.out.println(t.toString());
                    for (Participant p : t.getMembers()) {
                        System.out.printf("  - %-10s | %-10s | %-10s | Skill: %d%n", p.getName(), p.getPersonalityType(), p.getRole(), p.getSkillLevel());
                    }
                }
            }

            if (!teamFormationResult.remainderList().isEmpty()) {
                System.out.println("\nUnassigned participants: " + teamFormationResult.remainderList().size());
                for (Participant r : teamFormationResult.remainderList()) System.out.println("  " + r);
            }

            String saveCSVInput = CLIInputHandler.getValidatedInput("\nDo you want to save the teams as CSV? (yes/no): ", "^(?i)(y|n|yes|no)$", "Invalid input. Please type 'y', 'n', 'yes', or 'no'.");

            if (saveCSVInput.equalsIgnoreCase("y") || saveCSVInput.equalsIgnoreCase("yes")) {
                String fileName = String.format("teams_%s_size%d.csv", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")), teamSize);

                String path = service.saveTeamsToCSV(teams, fileName);
                System.out.println("Teams successfully saved at: '" + path + "'");
            }

        } catch (TeamFormationError e) {
            // If Team Formation fails, handle the exception
            System.out.println("\nTeam formation failed: " + e.getMessage());
            logger.info("Team formation failed: " + e.getMessage());
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            logger.log(Level.SEVERE, "An unexpected error occurred. Please try again.", e);
        }
    }
}