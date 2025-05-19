package org.server;



import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.model.Participant;
import org.model.Race;
import org.model.Team;
import org.persistence.ParticipantInterface;
import org.persistence.RaceInterface;
import org.persistence.TeamInterface;
import org.services.ContestException;
import org.services.ObserverInterface;
import org.services.ServiceInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServiceImpl implements ServiceInterface {
    private ParticipantInterface participantRepository;
    private TeamInterface teamRepository;
    private RaceInterface raceRepository;

    private Map<String, ObserverInterface> loggedClients;

    private static Logger logger = LogManager.getLogger(ServiceImpl.class);

    public ServiceImpl(ParticipantInterface participantRepository, TeamInterface teamRepository, RaceInterface raceRepository) {
        this.participantRepository = participantRepository;
        this.teamRepository = teamRepository;
        this.raceRepository = raceRepository;

        loggedClients=new ConcurrentHashMap<>();
    }

    public synchronized Map<String, List<Race>> getRacesByCapacity(){
        List<Race> races = (List<Race>) raceRepository.getAll();

        Map<String,List<Race>> racesMap = new HashMap<>();

        races.stream()
                .forEach(race -> {
                            List<Race> currentList = racesMap.getOrDefault(race.getEngineCapacity(),new ArrayList<>());

                            currentList.add(race);

                            racesMap.put(race.getEngineCapacity(),currentList);
                        }
                );
        return racesMap;
    }

    public synchronized Integer getNumberOfRaceParticipants(Race race){
        return raceRepository.getNumberOfParticipants(race.getId());
    }

    public synchronized List<Team> getAllTeams() {
        return (List<Team>) teamRepository.getAll();
    }

    public synchronized Team getTeamByName(String teamName){
        return teamRepository.getTeamByTeamName(teamName);
    }

    public synchronized List<Participant> getTeamMembers(Team team){
        return participantRepository.getTeamMembersForTeam(team.getId());
    }

    public synchronized String getRaceCapacity(Integer raceId) {
        return raceRepository.getRaceCapacityById(raceId);
    }

    public synchronized List<Race> getAllRaces() {
        return (List<Race>) raceRepository.getAll();
    }

    public synchronized Integer registerParticipant(String cnp, String name,Integer raceId,Integer teamId){
        Integer generatedId = null;
        if(teamId==-1){
            generatedId = participantRepository.saveNew(cnp,name,raceId,null);
        }else{
            generatedId = participantRepository.saveNew(cnp,name,raceId,teamId);
        }

        notifyNewParticipantRegistered(name);

        return generatedId;
    }

    public synchronized boolean validateLogin(String username, String password,ObserverInterface client) {
        boolean successfullLogin =  participantRepository.validateLogin(username,password);
        if(successfullLogin){
            loggedClients.put(username,client);
            notifyAdminLoggedIn(username);
        }
        return successfullLogin;
    }


    private final int defaultThreadsNo=3;
    private void notifyAdminLoggedIn(String username){
        ExecutorService executor= Executors.newFixedThreadPool(defaultThreadsNo);
        for(String adminUser : loggedClients.keySet()){
            ObserverInterface client=loggedClients.get(adminUser);
            if (client!=null && !adminUser.equals(username))
                executor.execute(() -> {
                    logger.debug("Notifying [" + adminUser + "] admin ["+username+"] logged in.");

                    try {
                        client.adminLoggedIn(username);
                    } catch (ContestException e) {
                        throw new RuntimeException(e);
                    }
                });
        }
        executor.shutdown();
    }

    private void notifyNewParticipantRegistered(String name) {
        ExecutorService executor= Executors.newFixedThreadPool(defaultThreadsNo);
        for(String adminUser : loggedClients.keySet()){
            ObserverInterface client=loggedClients.get(adminUser);
            if (client!=null)
                executor.execute(() -> {
                    logger.debug("Notifying [" + adminUser + "] participant ["+name+"] was registered.");

                    try {
                        client.newParticipantRegistered(name);
                    } catch (ContestException e) {
                        throw new RuntimeException(e);
                    }
                });
        }
        executor.shutdown();
    }
}
