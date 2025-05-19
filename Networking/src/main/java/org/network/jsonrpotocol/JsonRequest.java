package org.network.jsonrpotocol;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.model.Admin;
import org.model.Participant;
import org.model.Race;
import org.model.Team;
import org.network.rpcprotocol.RequestType;

public class JsonRequest {
    @JsonProperty("RequestType")
    private RequestType requestType;
    @JsonProperty("RequestRace")
    private Race requestRace;
    @JsonProperty("TeamName")
    private String teamName;
    @JsonProperty("RequestTeam")
    private Team requestTeam;
    @JsonProperty("RaceId")
    private int raceId;
    @JsonProperty("RequestParticipant")
    private Participant requestParticipant;
    @JsonProperty("RequestAdmin")
    private Admin requestAdmin;

    public JsonRequest(){}

    public RequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }

    public Race getRequestRace() {
        return requestRace;
    }

    public void setRequestRace(Race requestRace) {
        this.requestRace = requestRace;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public Team getRequestTeam() {
        return requestTeam;
    }

    public void setRequestTeam(Team requestTeam) {
        this.requestTeam = requestTeam;
    }

    public int getRaceId() {
        return raceId;
    }

    public void setRaceId(int raceId) {
        this.raceId = raceId;
    }

    public Participant getRequestParticipant() {
        return requestParticipant;
    }

    public void setRequestParticipant(Participant requestParticipant) {
        this.requestParticipant = requestParticipant;
    }

    public Admin getRequestAdmin() {
        return requestAdmin;
    }

    public void setRequestAdmin(Admin requestAdmin) {
        this.requestAdmin = requestAdmin;
    }
}
