package iit.edu.tms.model;

import java.util.*;

public class Team implements Comparable<Team> {
    // Team attributes
    private final String id;
    private final List<Participant> members;
    private final Map<String, Integer> roleCount;
    private final Map<String, Integer> gameCount;
    private double avgSkill;
    private int leaderCount;

    // Constructor to initialize a team
    public Team(String id) {
        this.id = id;
        this.members = new ArrayList<>();
        this.roleCount = new HashMap<>();
        this.gameCount = new HashMap<>();
        this.avgSkill = 0.0;
        this.leaderCount = 0;
    }

    // Setters and Getters
    public String getId() {
        return id;
    }

    public List<Participant> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public int getSize() {
        return members.size();
    }

    public double getAvgSkill() {
        return avgSkill;
    }

    public int getLeaderCount() {
        return leaderCount;
    }

    public Map<String, Integer> getRoleCount() {
        return Collections.unmodifiableMap(roleCount);
    }

    public Set<String> getGames() {
        return Collections.unmodifiableSet(gameCount.keySet());
    }

    // Add a participant and update team stats
    public void addMember(Participant p) {
        if (p == null) return;
        members.add(p);
        recalcAfterAdd(p);
    }

    // Remove a participant and recalculate all stats
    public void removeMember(Participant p) {
        if (p == null) return;
        if (members.remove(p)) recalcFull();
    }

    // Recalculate stats after adding a participant
    private void recalcAfterAdd(Participant p) {
        int n = members.size();
        avgSkill = ((avgSkill * (n - 1)) + p.getSkillLevel()) / n;
        if (p.getPersonalityType() == PersonalityType.LEADER) leaderCount++;
        roleCount.put(p.getRole().name(), roleCount.getOrDefault(p.getRole().name(), 0) + 1);
        gameCount.put(p.getGame(), gameCount.getOrDefault(p.getGame(), 0) + 1);
    }

    // Full recalculation of stats after removal
    private void recalcFull() {
        double sum = 0;
        leaderCount = 0;
        roleCount.clear();
        gameCount.clear();
        for (Participant p : members) {
            sum += p.getSkillLevel();
            if (p.getPersonalityType() == PersonalityType.LEADER) leaderCount++;
            roleCount.put(p.getRole().name(), roleCount.getOrDefault(p.getRole().name(), 0) + 1);
            gameCount.put(p.getGame(), gameCount.getOrDefault(p.getGame(), 0) + 1);
        }
        avgSkill = members.isEmpty() ? 0.0 : sum / members.size();
    }

    // Compare teams: size → avgSkill → leader count
    @Override
    public int compareTo(Team other) {
        if (other == null) return -1;
        // Sort by size (ascending), then average skill (ascending), then leader count (ascending)
        int cmp = Integer.compare(this.getSize(), other.getSize());
        if (cmp != 0) return cmp;

        cmp = Double.compare(this.getAvgSkill(), other.getAvgSkill());
        if (cmp != 0) return cmp;

        return Integer.compare(this.getLeaderCount(), other.getLeaderCount());
    }

    // Display team in table format
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Fixed column widths
        int pidWidth = 8;
        int nameWidth = 15;
        int persWidth = 12;
        int roleWidth = 12;
        int gameWidth = 12;
        int skillWidth = 5;

        // Total width for border
        int totalWidth = pidWidth + nameWidth + persWidth + roleWidth + gameWidth + skillWidth + 19; // 6 pipes + spaces

        String border = "+" + "-".repeat(totalWidth - 2) + "+";

        // Header
        String teamInfo = String.format("Team Size = %d | Avg Skill: %.2f", members.size(), avgSkill);
        String header = String.format("| TEAM: %-10s%63s |", id, teamInfo);

        sb.append(border).append("\n");
        sb.append(header).append("\n");
        sb.append(border).append("\n");

        // Column headers
        sb.append(String.format("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "s |\n", "PID", "Name", "Personality", "Role", "Game", "Skill"));
        sb.append(border).append("\n");

        List<Participant> sortedMembers = new ArrayList<>(members);
        sortedMembers.sort((p1, p2) -> {
            int o1 = p1.getPersonalityType() != null ? p1.getPersonalityType().getPriority() : Integer.MAX_VALUE;
            int o2 = p2.getPersonalityType() != null ? p2.getPersonalityType().getPriority() : Integer.MAX_VALUE;
            return Integer.compare(o1, o2);
        });

        // Participant rows
        for (Participant p : sortedMembers) {
            sb.append(String.format("| %-" + pidWidth + "s | %-" + nameWidth + "s | %-" + persWidth + "s | %-" + roleWidth + "s | %-" + gameWidth + "s | %-" + skillWidth + "d |\n", p.getId(), p.getName(), p.getPersonalityType() != null ? p.getPersonalityType().name() : "N/A", p.getRole().name(), p.getGame() != null ? p.getGame() : "N/A", p.getSkillLevel()));
        }

        sb.append(border).append("\n");
        return sb.toString();
    }
}
