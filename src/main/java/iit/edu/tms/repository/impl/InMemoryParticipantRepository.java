package iit.edu.tms.repository.impl;

import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryParticipantRepository implements ParticipantRepository {
    private final ConcurrentMap<String, Participant> participantsById = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Participant> participantsByEmail = new ConcurrentHashMap<>();
    private final List<Participant> participantList = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void saveParticipant(Participant participant) {
        participantsById.put(participant.getId(), participant);
        participantsByEmail.put(participant.getEmail(), participant);
        participantList.add(participant);
    }

    @Override
    public void saveAllParticipants(List<Participant> participants) {
        synchronized (participantList) {
            for (Participant p : participants) {
                participantsById.put(p.getId(), p);
                participantsByEmail.put(p.getEmail(), p);
                participantList.add(p);
            }
        }
    }

    @Override
    public boolean isParticipantIdExist(String id) {
        return participantsById.containsKey(id);
    }

    @Override
    public boolean isParticipantEmailExist(String email) {
        return participantsByEmail.containsKey(email);
    }

    @Override
    public Set<String> getAllParticipantIds() {
        return participantsById.keySet();
    }

    @Override
    public Set<String> getAllParticipantEmails() {
        return participantsByEmail.keySet();
    }

    @Override
    public Optional<Participant> findById(String id) {
        return Optional.ofNullable(participantsById.get(id));
    }

    public List<Participant> getAllParticipants() {
        synchronized (participantList) {
            return new ArrayList<>(participantList);
        }
    }
}
