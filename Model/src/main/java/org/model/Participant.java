package org.model;

public class Participant extends Entity<Integer>{

    private String cnp;
    private String name;
    private Integer teamId;
    private Integer raceId;

    public Participant(Integer id, String cnp, String name, Integer teamId, Integer raceId) {
        super(id);
        this.cnp = cnp;
        this.name = name;
        this.teamId = teamId;
        this.raceId = raceId;
    }

    public Participant(Integer id, String cnp, String name, Integer raceId) {
        super(id);
        this.cnp = cnp;
        this.name = name;
        this.teamId = null;
        this.raceId = raceId;
    }

    public Participant() {
    }

    public String getCnp() {
        return cnp;
    }

    public void setCnp(String cnp) {
        this.cnp = cnp;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public void setTeamId(Integer teamId) {
        this.teamId = teamId;
    }

    public Integer getRaceId() {
        return raceId;
    }

    public void setRaceId(Integer raceId) {
        this.raceId = raceId;
    }

    @Override
    public String toString() {
        return "Participant{" +
                "id='" + super.getId()+ '\'' +
                "cnp='" + cnp + '\'' +
                ", name='" + name + '\'' +
                ", teamId=" + teamId +
                ", raceId=" + raceId +
                '}';
    }
}
