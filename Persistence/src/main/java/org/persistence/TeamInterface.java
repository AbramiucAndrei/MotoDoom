package org.persistence;


import org.model.Team;

public interface TeamInterface extends Repository<Integer, Team>{
    Team getTeamByTeamName(String teamName);
}
