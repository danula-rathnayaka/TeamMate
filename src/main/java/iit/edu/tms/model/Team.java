package iit.edu.tms.model;

import java.util.*;

public class Team implements Comparable<Team> {
    private final String id;
    private final List<Participant> members;
    private final Map<String, Integer> roleCount;
    private final Map<GameType, Integer> gameCount;
    private double avgSkill;
    private int leaderCount;

    public Team(String id) {
        this.id = id;
        this.members = new ArrayList<>();
        this.roleCount = new HashMap<>();
        this.gameCount = new EnumMap<>(GameType.class);
        this.avgSkill = 0.0;
        this.leaderCount = 0;
    }

    public String getId() {
        return id;
    }

    public List<Participant> getMembers() {
        return members;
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

    public Set<GameType> getGames() {
        return Collections.unmodifiableSet(gameCount.keySet());
    }

    public void addMember(Participant p) {
        if (p == null) return;
        members.add(p);
        recalcAfterAdd(p);
    }

    public void removeMember(Participant p) {
        if (p == null) return;
        if (members.remove(p)) recalcFull();
    }

    private void recalcAfterAdd(Participant p) {
        int n = members.size();
        avgSkill = ((avgSkill * (n - 1)) + p.getSkillLevel()) / n;
        if (p.getPersonalityType() != null && p.getPersonalityType().name().equals("LEADER")) leaderCount++;
        roleCount.put(p.getRole().name(), roleCount.getOrDefault(p.getRole().name(), 0) + 1);
        gameCount.put(p.getGame(), gameCount.getOrDefault(p.getGame(), 0) + 1);
    }

    private void recalcFull() {
        double sum = 0;
        leaderCount = 0;
        roleCount.clear();
        gameCount.clear();
        for (Participant p : members) {
            sum += p.getSkillLevel();
            if (p.getPersonalityType() != null && p.getPersonalityType().name().equals("LEADER")) leaderCount++;
            roleCount.put(p.getRole().name(), roleCount.getOrDefault(p.getRole().name(), 0) + 1);
            gameCount.put(p.getGame(), gameCount.getOrDefault(p.getGame(), 0) + 1);
        }
        avgSkill = members.isEmpty() ? 0.0 : sum / members.size();
    }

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

    @Override
    public String toString() {
        String sb = "Team{id='" + id + "', size=" + getSize() +
                ", avgSkill=" + String.format("%.2f", avgSkill) +
                ", leaders=" + leaderCount +
                ", roles=" + roleCount +
                ", games=" + gameCount.keySet() + "}";
        return sb;
    }
}
