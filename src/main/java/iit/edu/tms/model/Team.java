package iit.edu.tms.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// TODO
public class Team {
    private final String id;
    private final List<Participant> members;

    public Team(String id) {
        this.id = id;
        this.members = new ArrayList<>();
    }

    public Team(String id, List<Participant> members) {
        this.id = id;
        this.members = new ArrayList<>(members);
    }

    public String getId() {
        return id;
    }

    public List<Participant> getMembers() {
        return members;
    }

    public void addMember(Participant participant) {
        if (participant != null) members.add(participant);
    }

    public int size() {
        return members.size();
    }

    @Override
    public String toString() {
        return "Team{" +
                "id='" + id + '\'' +
                ", members=" + members.size() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team)) return false;
        Team team = (Team) o;
        return Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
