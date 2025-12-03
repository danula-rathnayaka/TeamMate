package iit.edu.tms.service;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationException;
import iit.edu.tms.service.result.FormationOptions;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.ValidationResult;

import java.util.List;

public interface TeamService {
    TeamFormationResult formTeams(Integer teamSize, ValidationResult report, FormationOptions opts, int maxSameGamePerTeam, OrganizerSession session) throws TeamFormationException;

    ValidationResult validateDataset(int teamSize) throws TeamFormationException;

    FormationOptions askUserForFormationOptions(ValidationResult report);

    int computeGameCap(ValidationResult report, int teamSize, FormationOptions opts);

    List<Team> optimizeTeamSkillBalance(
            List<Team> teams,
            int teamSize,
            int maxSameGamePerTeam,
            int maxIter,
            double targetGap,
            int K
    );

    String saveTeamsToCSV(List<Team> teams, List<Participant> unassigned, String s) throws TeamFormationException;
}
