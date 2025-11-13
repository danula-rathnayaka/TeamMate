package iit.edu.tms.model;

import java.util.List;

public record TeamFormationResult(List<Team> teams, List<Participant> remainderList) {
}
