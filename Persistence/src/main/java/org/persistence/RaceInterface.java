package org.persistence;



import org.model.Race;

import java.util.List;

public interface RaceInterface extends Repository<Integer, Race> {

    List<Race> getRacesByEngineCapacity(String engineCapacity);

    Integer getNumberOfParticipants(Integer raceId);

    String getRaceCapacityById(Integer raceId);
}
