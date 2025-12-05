package iit.edu.tms.service;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.service.result.FormationOptionsResult;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.ValidationResult;

import java.util.List;

public interface TeamService {
    // Form teams with validation report and formatting options
    TeamFormationResult formTeams(ValidationResult report, FormationOptionsResult opts, OrganizerSession session) throws TeamFormationException;

    ValidationResult validateDataset(int teamSize) throws TeamFormationException; // Validate dataset with team size

    FormationOptionsResult askUserForFormationOptions(ValidationResult report); // Get users custom preferences

    String saveTeamsToCSV(List<Team> teams, List<Participant> unassigned, String filename) throws TeamFormationException; // Save formed teams to csv
}
