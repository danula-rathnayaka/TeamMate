package iit.edu.tms.service;

import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.TeamFormationResult;

public interface TeamService {
    TeamFormationResult formTeams(Integer teamSize) throws TeamFormationError;
}
