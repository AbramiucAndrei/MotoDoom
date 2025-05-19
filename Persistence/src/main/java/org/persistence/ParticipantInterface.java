package org.persistence;



import org.model.Participant;

import java.util.List;

public interface ParticipantInterface extends Repository<Integer, Participant>{

    List<Participant> getParticipantsForRace(int raceId);
    List<Participant> getTeamMembersForTeam(int teamId);
    Integer saveNew(String cnp, String name,Integer raceId,Integer teamId);
    boolean validateLogin(String username,String password);
}
