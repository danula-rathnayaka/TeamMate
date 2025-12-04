package iit.edu.tms.service.task;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.service.result.TeamScoreResult;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

public class BestTeamTask implements Callable<TeamScoreResult> {
    private final Team team;
    private final Participant participant;
    private final Integer teamSize;
    private final Integer maxSameGamePerTeam;
    private final Double globalAvgSkill;

    public BestTeamTask(Team team, Participant participant, Integer teamSize, Integer maxSameGamePerTeam, Double globalAvgSkill) {
        this.team = team;
        this.participant = participant;
        this.teamSize = teamSize;
        this.maxSameGamePerTeam = maxSameGamePerTeam;
        this.globalAvgSkill = globalAvgSkill;
    }

    @Override
    public TeamScoreResult call() throws Exception {
        // --- Hard constraints ---
        if (this.team.getSize() >= teamSize) return new TeamScoreResult(team, Double.NEGATIVE_INFINITY);
        long sameGameCount = team.getMembers().stream().filter(m -> m.getGame().equals(participant.getGame())).count();
        if (sameGameCount >= maxSameGamePerTeam) return new TeamScoreResult(team, Double.NEGATIVE_INFINITY);

        // Smaller teams get higher preference (to balance sizes)
        double sizeScore = (teamSize - this.team.getSize()) / (double) teamSize;

        // Compute what team avg skill would become if this participant joins
        double newAvgSkill = ((this.team.getAvgSkill() * this.team.getSize()) + this.participant.getSkillLevel()) / (this.team.getSize() + 1);

        // Measure how close the new average is to the global average, if closer, it's a good addition
        double oldDiff = Math.abs(this.team.getAvgSkill() - globalAvgSkill);
        double newDiff = Math.abs(newAvgSkill - globalAvgSkill);
        double improvement = oldDiff - newDiff;

        // Convert improvement to positive score (higher is better), if newDiff is smaller (closer to global average), improvement > 0
        double skillScore = 0.5 + improvement; // baseline 0.5 prevents negatives
        if (skillScore < 0) skillScore = 0;    // clamp lower bound
        if (skillScore > 1) skillScore = 1;    // clamp upper bound

        // Role diversity score
        Set<String> rolesBefore = this.team.getMembers().stream().map(m -> m.getRole().name()).collect(Collectors.toSet());

        Set<String> rolesAfter = new HashSet<>(rolesBefore);
        rolesAfter.add(participant.getRole().name());
        // The more unique roles, the better (cap at 3)
        double roleScore = Math.min(1.0, rolesAfter.size() / 3.0);

        // --- Game diversity score (Soft Constraint) ---
        // Even if we are allowed to add more same-game players (relaxed cap), we prefer not to.
        // Score is higher if the team has fewer people playing this game.
        double gameScore = 1.0 - ((double) sameGameCount / teamSize);

        // --- Team balance score (prefer even distribution of members) ---
        double sizeBalancePenalty = Math.abs((this.team.getSize() + 1) - (teamSize / 2.0)) / (double) teamSize;
        double balanceScore = 1.0 - sizeBalancePenalty;

        // --- Random tie-breaker to add slight variety ---
        double rand = new Random().nextDouble() * 0.05;

        // Adjust weights depending on your priorities
        // Reduced Skill/Size slightly to make room for Game Diversity
        double score = (0.30 * sizeScore) + (0.35 * skillScore) 
                + (0.15 * roleScore) + (0.15 * gameScore) 
                + (0.05 * balanceScore) + rand;


        return new TeamScoreResult(team, score);
    }
}
