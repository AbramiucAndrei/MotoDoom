package org.network.jsonrpotocol;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.model.Participant;
import org.model.Race;
import org.model.Team;
import org.network.rpcprotocol.ResponseType;

import java.util.List;
import java.util.Map;

public class JsonResponse {

    //
    private ResponseType type;

    //
    private String errorMessage;

    // @JsonProperty("ResponseParticipant")
    private Participant responseParticipant;

    // @JsonProperty("ReponseRace") // Preserves the typo from C# class
    private Race reponseRace;

    // @JsonProperty("ResponseTeam")
    private Team responseTeam;

    // @JsonProperty("Participants")
    private List<Participant> participants;

    // @JsonProperty("Races")
    private List<Race> races;

    // @JsonProperty("Teams")
    private List<Team> teams;

    // @JsonProperty("RacesMap")
    private Map<String, List<Race>> racesMap;

    // @JsonProperty("ResponseInteger")
    private int responseInteger;

    // @JsonProperty("ResponseString")
    private String responseString;

    public JsonResponse() {
    }

    @Override
    public String toString() {
        return "JsonResponse{" +
                "type=" + type +
                ", errorMessage='" + errorMessage + '\'' +
                ", responseParticipant=" + responseParticipant +
                ", reponseRace=" + reponseRace +
                ", responseTeam=" + responseTeam +
                ", participants=" + participants +
                ", races=" + races +
                ", teams=" + teams +
                ", racesMap=" + racesMap +
                ", responseInteger=" + responseInteger +
                ", responseString='" + responseString + '\'' +
                '}';
    }

    // Getters and setters
    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Participant getResponseParticipant() {
        return responseParticipant;
    }

    public void setResponseParticipant(Participant responseParticipant) {
        this.responseParticipant = responseParticipant;
    }

    public Race getReponseRace() {
        return reponseRace;
    }

    public void setReponseRace(Race reponseRace) {
        this.reponseRace = reponseRace;
    }

    public Team getResponseTeam() {
        return responseTeam;
    }

    public void setResponseTeam(Team responseTeam) {
        this.responseTeam = responseTeam;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public List<Race> getRaces() {
        return races;
    }

    public void setRaces(List<Race> races) {
        this.races = races;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }

    public Map<String, List<Race>> getRacesMap() {
        return racesMap;
    }

    public void setRacesMap(Map<String, List<Race>> racesMap) {
        this.racesMap = racesMap;
    }

    public int getResponseInteger() {
        return responseInteger;
    }

    public void setResponseInteger(int responseInteger) {
        this.responseInteger = responseInteger;
    }

    public String getResponseString() {
        return responseString;
    }

    public void setResponseString(String responseString) {
        this.responseString = responseString;
    }
}

