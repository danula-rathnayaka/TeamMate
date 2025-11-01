package iit.edu.tms.repository.impl;

import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InMemoryParticipantRepository implements ParticipantRepository {
    private final Map<String, Participant> participantsById = new HashMap<>();
    private final Set<String> emails = new HashSet<>();

    @Override
    public void saveParticipant(Participant participant) {
        participantsById.put(participant.getId(), participant);
        emails.add(participant.getEmail());
    }

    @Override
    public boolean isParticipantIdExist(String id) {
        return participantsById.containsKey(id);
    }

    @Override
    public boolean isParticipantEmailExist(String email) {
        return emails.contains(email);
    }
}
