package org.services;



import org.model.Participant;
import org.model.Race;
import org.model.Team;

import java.util.List;
import java.util.Map;

public interface ServiceInterface {
    Map<String, List<Race>> getRacesByCapacity() throws ContestException;

    Integer getNumberOfRaceParticipants(Race race) throws ContestException;

    List<Team> getAllTeams() throws ContestException;

    Team getTeamByName(String teamName) throws ContestException;

    List<Participant> getTeamMembers(Team team) throws ContestException;

    String getRaceCapacity(Integer raceId) throws ContestException;

    List<Race> getAllRaces() throws ContestException;

    Integer registerParticipant(String cnp, String name, Integer raceId, Integer teamId) throws ContestException;

    boolean validateLogin(String username, String password, ObserverInterface client) throws ContestException;
}
