package org.model;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

@jakarta.persistence.Entity
@Access(AccessType.PROPERTY)
@Table(name = "team")
public class Team extends Entity<Integer>{
    private String teamName;

    public Team(Integer id, String teamName) {
        super(id);
        this.teamName = teamName;
    }

    public Team() {
    }

    @Column(name = "team_name")
    public String getTeamName() {
        return teamName;
    }
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    @Override
    public String toString() {
        return "Team{" +
                "teamName='" + teamName + '\'' +
                '}';
    }
}
