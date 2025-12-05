package iit.edu.tms;

import iit.edu.tms.controller.CSVController;
import iit.edu.tms.controller.ParticipantController;
import iit.edu.tms.controller.TeamController;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.repository.impl.CSVParticipantRepository;
import iit.edu.tms.repository.impl.TeamCSVRepositoryImpl;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.impl.CSVServiceImpl;
import iit.edu.tms.service.impl.ParticipantServiceImpl;
import iit.edu.tms.service.impl.TeamServiceImpl;
import iit.edu.tms.util.CLIInputHandler;

public class Main {
    public static void main(String[] args) {
        // Repository for participant data backed by CSV file
        ParticipantRepository participantRepository = new CSVParticipantRepository("database/participants.csv"); // SQ UPD - 1.1 & VAP 1.1 & RP 1.1 & ITF 1.1
        // Repository for team related CSV operations
        TeamCSVRepository teamCSVRepository = new TeamCSVRepositoryImpl(); // SQ ITF 1.2

        // Service to handle CSV import operations
        CSVService csvService = new CSVServiceImpl(participantRepository); // SQ UPD - 1.2
        // Service for managing participant operations
        ParticipantService participantService = new ParticipantServiceImpl(participantRepository); // SQ VAP - 1.2 & RP 1.2
        // Service for forming and managing teams
        TeamService teamService = new TeamServiceImpl(participantRepository, teamCSVRepository); // SQ ITF 1.3

        // Controller for CSV import interaction
        CSVController csvController = new CSVController(csvService); // SQ UPD - 1.3
        // Controller for participant management interaction
        ParticipantController participantController = new ParticipantController(participantService); // SQ VAP - 1.3 & RP 1.3
        // Controller for team management interaction
        TeamController teamController = new TeamController(teamService); // SQ ITF 1.4

        while (true) {
            // Display main menu
            System.out.println("\n==== Team Management System ====");
            System.out.println("1. Import Participants from CSV");
            System.out.println("2. Register Participant");
            System.out.println("3. View All Participants");
            System.out.println("4. Form Teams");
            System.out.println("5. Exit");

            // Get validated user input for menu choice
            String choice = CLIInputHandler.getValidatedInput(
                    "Please select an option (1-5): ",
                    "^[1-5]$", // regex to ensure valid choice
                    "Invalid choice. Enter 1, 2, 3, 4, or 5."
            );

            // Perform action based on user choice
            switch (choice) {
                case "1" -> csvController.importFromCSV(); // SQ UPD - 2.1
                case "2" -> participantController.registerParticipant(); // SQ RP 2.1
                case "3" -> participantController.viewAllParticipants(); // SQ VAP - 2.1
                case "4" -> teamController.formTeams();// SQ ITF 2.1
                case "5" -> { // Exit the application
                    System.out.println("Exiting... Goodbye!");
                    return; // Terminate the main loop and program
                }
                default -> System.err.println("Unexpected choice. Try again."); // Safety fallback (should not occur due to validation)
            }
        }
    }
}
