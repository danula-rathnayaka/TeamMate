package iit.edu.tms.service.result;

import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.RoleType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ValidationResult {
    private int total;
    private int numTeams;
    private int teamSize;
    private long leaders;
    private long thinkers;
    private long balanced;
    private long observers;
    private Map<RoleType, Long> roleCounts;
    private Map<GameType, Long> gameCounts;
    private int leftover;
    private List<Participant> participants;

    // Getter and Setter methods for each private field
    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getNumTeams() {
        return numTeams;
    }

    public void setNumTeams(int numTeams) {
        this.numTeams = numTeams;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        this.teamSize = teamSize;
    }

    public long getLeaders() {
        return leaders;
    }

    public void setLeaders(long leaders) {
        this.leaders = leaders;
    }

    public long getThinkers() {
        return thinkers;
    }

    public void setThinkers(long thinkers) {
        this.thinkers = thinkers;
    }

    public long getBalanced() {
        return balanced;
    }

    public void setBalanced(long balanced) {
        this.balanced = balanced;
    }

    public long getObservers() {
        return observers;
    }

    public void setObservers(long observers) {
        this.observers = observers;
    }

    public Map<RoleType, Long> getRoleCounts() {
        return roleCounts;
    }

    public void setRoleCounts(Map<RoleType, Long> roleCounts) {
        this.roleCounts = roleCounts;
    }

    public Map<GameType, Long> getGameCounts() {
        return gameCounts;
    }

    public void setGameCounts(Map<GameType, Long> gameCounts) {
        this.gameCounts = gameCounts;
    }

    public int getLeftover() {
        return leftover;
    }

    public void setLeftover(int leftover) {
        this.leftover = leftover;
    }

    public List<Participant> getParticipants() {
        return this.participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    // Role shortage messages
    public Map<RoleType, String> roleShortageMessages() {
        Map<RoleType, String> out = new HashMap<>();
        if (roleCounts == null) return out;
        for (Map.Entry<RoleType, Long> e : roleCounts.entrySet()) {
            long count = e.getValue();
            if (count < numTeams) {
                out.put(e.getKey(), "Only " + count + " members for role " + e.getKey() + " (recommended >= " + numTeams + " for 1 per team)");
            }
        }
        return out;
    }

    // Get warnings based on current data
    public List<String> getWarnings() {
        List<String> w = new ArrayList<>();
        if (leaders < numTeams) w.add("Not enough Leaders: " + leaders + " for " + numTeams + " teams.");
        if (leaders > numTeams) w.add("Too many Leaders: " + leaders + " for " + numTeams + " teams.");
        if (thinkers < numTeams) w.add("Thinkers fewer than teams (recommended 1-2 per team). count=" + thinkers);
        if (roleCounts != null && roleCounts.size() < 3)
            w.add("Very few distinct roles in dataset: " + roleCounts.keySet());
        if (leftover != 0) w.add("Leftover participants after exact division: " + leftover);
        if (gameCounts != null) {
            long maxFreq = gameCounts.values().stream().mapToLong(Long::longValue).max().orElse(0L);
            if (maxFreq > total * 0.6)
                w.add("High concentration: one game has " + maxFreq + " players (>60% of dataset).");
        }
        if (!this.roleShortageMessages().isEmpty()) w.add("Role distribution issues detected");
        return w;
    }

    // Print the details
    public void print() {
        System.out.println("Total participants: " + this.participants.size());
        System.out.println("Calculated number of teams: " + this.numTeams + " (remainder: " + leftover + ")");

        System.out.println("Personality Types:");
        System.out.println("  Leaders=" + leaders +
                ", Thinkers=" + thinkers +
                ", Balanced=" + balanced +
                ", Observers=" + observers);

        System.out.println("Roles:");
        System.out.print("  ");
        boolean first = true;
        for (Map.Entry<RoleType, Long> entry : roleCounts.entrySet()) {
            if (!first) System.out.print(", ");
            System.out.print(entry.getKey() + "=" + entry.getValue());
            first = false;
        }
        System.out.println();

        System.out.println("Games:");
        System.out.print("  ");
        first = true;
        for (Map.Entry<GameType, Long> entry : gameCounts.entrySet()) {
            if (!first) System.out.print(", ");
            System.out.print(entry.getKey() + "=" + entry.getValue());
            first = false;
        }

    }
}