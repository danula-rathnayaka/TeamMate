package iit.edu.tms.service.result;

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
    private Map<String, Long> gameCounts;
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

    public Map<String, Long> getGameCounts() {
        return gameCounts;
    }

    public void setGameCounts(Map<String, Long> gameCounts) {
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

    // Generate role shortage warning messages
    public Map<RoleType, String> roleShortageMessages() {
        Map<RoleType, String> out = new HashMap<>();
        if (roleCounts == null || roleCounts.isEmpty()) return out;

        int minRolesPerTeam = teamSize <= 5 ? 3 : Math.min(teamSize, roleCounts.size());

        if (roleCounts.size() < minRolesPerTeam) {
            out.put(null, "Not enough distinct role types to satisfy minimum "
                    + minRolesPerTeam + " roles per team.");
            return out;
        }

        List<Map.Entry<RoleType, Long>> sorted = new ArrayList<>(roleCounts.entrySet());
        sorted.sort(Map.Entry.comparingByValue());

        for (int i = 0; i < minRolesPerTeam; i++) {
            Map.Entry<RoleType, Long> e = sorted.get(i);
            long count = e.getValue();

            if (count < 1) {
                out.put(e.getKey(),
                        "Insufficient members in role " + e.getKey() +
                                " to guarantee " + minRolesPerTeam +
                                " distinct roles per team.");
            }
        }

        return out;
    }

    // Generate general warnings based on participant distribution
    public List<String> getWarnings() {
        List<String> w = new ArrayList<>();

        // Leaders check
        if (leaders < numTeams) w.add("Not enough Leaders: " + leaders + " for " + numTeams + " teams.");
        if (leaders > numTeams) w.add("Too many Leaders: " + leaders + " for " + numTeams + " teams.");

        // Thinkers check
        if (thinkers < numTeams) w.add("Thinkers fewer than teams: " + thinkers + ".");

        // Balanced participants check
        long balancedNeeded = Math.max(0, (numTeams) - (leaders + thinkers));
        if (balanced < balancedNeeded)
            w.add("Not enough Balanced participants to fill teams. Needed at least " + balancedNeeded + ", available: " + balanced);

        //  Role Diversity Check
        if (roleCounts != null && !roleCounts.isEmpty()) {
            // Minimum distinct roles per team
            int minRolesPerTeam = teamSize <= 5 ? 3 : Math.min(teamSize, roleCounts.size());

            // Check if dataset has enough participants to assign at least minRolesPerTeam per team
            int totalRequiredRoleSlots = minRolesPerTeam * numTeams;

            if (total < totalRequiredRoleSlots) {
                w.add("Role distribution may be insufficient: Need at least " + totalRequiredRoleSlots + " participants across " + minRolesPerTeam + " roles per team.");
            }
        }

        // Leftover participants after division
        if (leftover != 0) w.add("Leftover participants after exact division: " + leftover);

        // Game/Sport variety
        if (gameCounts != null) {
            long maxFreq = gameCounts.values().stream().mapToLong(Long::longValue).max().orElse(0L);
            int maxPerTeam = (int) Math.ceil(teamSize * 0.5);
            if (maxFreq > (long) numTeams * maxPerTeam)
                w.add("High concentration: one game has " + maxFreq + " players (> " + maxPerTeam + " per team).");
        }

        return w;
    }

    // Print detailed validation results
    public void print() {
        System.out.println("\nTotal participants: " + this.participants.size());
        System.out.println("Calculated number of teams: " + this.numTeams + " (remainder: " + leftover + ")");

        System.out.println("Personality Types:");
        System.out.println("  Leaders=" + leaders + ", Thinkers=" + thinkers + ", Balanced=" + balanced + ", Observers=" + observers);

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
        for (Map.Entry<String, Long> entry : gameCounts.entrySet()) {
            if (!first) System.out.print(", ");
            System.out.print(entry.getKey() + "=" + entry.getValue());
            first = false;
        }
    }
}