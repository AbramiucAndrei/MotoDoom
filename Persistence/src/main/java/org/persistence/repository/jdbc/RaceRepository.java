package org.persistence.repository.jdbc;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.model.Race;
import org.persistence.RaceInterface;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class RaceRepository implements RaceInterface {

    private JdbcUtils jdbcUtils;
    private static final Logger logger = LogManager.getLogger();

    public RaceRepository(Properties props) {
        logger.info("Initializing RaceRepository with properties: {}", props);
        this.jdbcUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Race> getAll() {
        logger.traceEntry("Getting all races");

        List<Race> races = new ArrayList<>();
        String query = "SELECT * FROM race";

        try (Statement stmt = jdbcUtils.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Integer id = rs.getInt("id");
                String engineCapacity = rs.getString("engineCapacity");
                String raceName = rs.getString("raceName");

                Race race = new Race(id, engineCapacity,raceName);
                races.add(race);
            }
            logger.info("Retrieved {} races", races.size());
        } catch (SQLException e) {
            logger.error("Error fetching all races: ", e);
        }

        logger.traceExit("Returning races list");
        return races;
    }

    @Override
    public Race getById(Integer id) {
        logger.traceEntry("Getting race with id: {}", id);

        String query = "SELECT * FROM race WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String engineCapacity = rs.getString("engine_capacity");
                String raceName = rs.getString("raceName");

                logger.info("Found race with id: {}", id);
                return new Race(id, engineCapacity,raceName);
            }
        } catch (SQLException e) {
            logger.error("Error fetching race with id: {}", id, e);
        }

        logger.info("Race with id: {} not found", id);
        return null;
    }

    @Override
    public Race save(Race entity) {
        logger.traceEntry("Saving race with id: {}", entity.getId());

        String query = "INSERT INTO race (id, engineCapacity,raceName) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, entity.getId());
            pstmt.setString(2, entity.getEngineCapacity());
            pstmt.setString(3,entity.getRaceName());
            pstmt.executeUpdate();
            logger.info("Successfully saved race with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error saving race with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning saved race with id: {}", entity.getId());
        return entity;
    }

    @Override
    public Race delete(Integer id) {
        logger.traceEntry("Deleting race with id: {}", id);

        Race race = getById(id);
        if (race != null) {
            String query = "DELETE FROM race WHERE id = ?";
            try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                logger.info("Successfully deleted race with id: {}", id);
            } catch (SQLException e) {
                logger.error("Error deleting race with id: {}", id, e);
            }
        } else {
            logger.warn("Race with id: {} not found for deletion", id);
        }

        logger.traceExit("Returning deleted race: {}", race);
        return race;
    }

    @Override
    public Race update(Race entity) {
        logger.traceEntry("Updating race with id: {}", entity.getId());

        String query = "UPDATE race SET engineCapacity = ?,raceName = ?  WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setString(1, entity.getEngineCapacity());
            pstmt.setString(2,entity.getRaceName());
            pstmt.setInt(3, entity.getId());
            pstmt.executeUpdate();
            logger.info("Successfully updated race with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error updating race with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning updated race with id: {}", entity.getId());
        return entity;
    }

    @Override
    public List<Race> getRacesByEngineCapacity(String engineCapacity) {
        List<Race> raceList = new ArrayList<>();
        logger.traceEntry("Getting race by engine capacity: {}", engineCapacity);

        String query = "SELECT * FROM race WHERE engineCapacity = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setString(1, engineCapacity);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Integer id = rs.getInt("id");
                String capacity = rs.getString("engineCapacity");
                String raceName = rs.getString("raceName");

                logger.info("Found race with engine capacity: {}", engineCapacity);
                raceList.add(new Race(id,capacity,raceName));
            }
        } catch (SQLException e) {
            logger.error("Error fetching race by engine capacity: {}", engineCapacity, e);
        }

        logger.info("Race with engine capacity: {} not found", engineCapacity);
        return raceList;
    }

    @Override
    public Integer getNumberOfParticipants(Integer raceId) {
        logger.traceEntry("Getting number of participants for race id: {}", raceId);

        String query = "SELECT COUNT(*) AS participant_count FROM participants WHERE race_id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, raceId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int participantCount = rs.getInt("participant_count");
                logger.info("Number of participants for race id {}: {}", raceId, participantCount);
                return participantCount;
            }
        } catch (SQLException e) {
            logger.error("Error fetching number of participants for race id: {}", raceId, e);
        }

        logger.info("No participants found for race id: {}", raceId);
        return 0;
    }

    @Override
    public String getRaceCapacityById(Integer raceId) {
        logger.traceEntry("Getting engine capacity for race id: {}", raceId);

        String query = "SELECT engineCapacity FROM race WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, raceId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String engineCapacity = rs.getString("engineCapacity");
                logger.info("Found engine capacity for race id {}: {}", raceId, engineCapacity);
                return engineCapacity;
            }
        } catch (SQLException e) {
            logger.error("Error fetching engine capacity for race id: {}", raceId, e);
        }

        logger.info("No engine capacity found for race id: {}", raceId);
        return null; // Return null if not found or in case of an error
    }
}
