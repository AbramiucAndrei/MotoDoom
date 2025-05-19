package org.persistence.repository.jdbc;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//import org.example.domain.Participant;
//import org.example.utils.JdbcUtils;
import org.model.Participant;
import org.persistence.ParticipantInterface;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ParticipantRepository implements ParticipantInterface {

    private JdbcUtils jdbcUtils;
    private static final Logger logger = LogManager.getLogger();

    public ParticipantRepository(Properties props) {
        logger.info("Initializing ParticipantRepository with properties: {}", props);
        this.jdbcUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Participant> getAll() {
        logger.traceEntry("Getting all participants");

        List<Participant> participants = new ArrayList<>();
        String query = "SELECT * FROM participants";

        try (Statement stmt = jdbcUtils.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Integer id = rs.getInt("id");
                String cnp = rs.getString("cnp");
                Integer teamId = (Integer) rs.getObject("team_id"); // Can be null
                String name = rs.getString("name");
                Integer raceId = rs.getInt("race_id");

                Participant participant = new Participant(id, cnp, name, teamId, raceId);
                participants.add(participant);
            }
            logger.info("Retrieved {} participants", participants.size());
        } catch (SQLException e) {
            logger.error("Error fetching all participants: ", e);
        }

        logger.traceExit("Returning participants list");
        return participants;
    }

    @Override
    public Participant getById(Integer id) {
        logger.traceEntry("Getting participant with id: {}", id);

        String query = "SELECT * FROM participants WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Integer pid = rs.getInt("id");
                String cnp = rs.getString("cnp");
                Integer teamId = (Integer) rs.getObject("team_id"); // Can be null
                String name = rs.getString("name");
                Integer raceId = rs.getInt("race_id");

                Participant participant = new Participant(pid, cnp, name, teamId, raceId);
                logger.info("Found participant with id: {}", id);
                return participant;
            }
        } catch (SQLException e) {
            logger.error("Error fetching participant with id: {}", id, e);
        }

        logger.info("Participant with id: {} not found", id);
        return null;
    }

    @Override
    public Participant save(Participant entity) {
        logger.traceEntry("Saving participant with id: {}", entity.getId());

        String query = "INSERT INTO participants (id, cnp, team_id, name, race_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, entity.getId());
            pstmt.setString(2, entity.getCnp());

            if (entity.getTeamId() != null) {
                pstmt.setInt(3, entity.getTeamId());
            } else {
                pstmt.setNull(3, Types.INTEGER); // Set NULL for team_id
            }

            pstmt.setString(4, entity.getName());
            pstmt.setInt(5, entity.getRaceId());
            pstmt.executeUpdate();
            logger.info("Successfully saved participant with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error saving participant with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning saved participant with id: {}", entity.getId());
        return entity;
    }

    @Override
    public Participant delete(Integer id) {
        logger.traceEntry("Deleting participant with id: {}", id);

        Participant participant = getById(id);
        if (participant != null) {
            String query = "DELETE FROM participants WHERE id = ?";
            try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                logger.info("Successfully deleted participant with id: {}", id);
            } catch (SQLException e) {
                logger.error("Error deleting participant with id: {}", id, e);
            }
        } else {
            logger.warn("Participant with id: {} not found for deletion", id);
        }

        logger.traceExit("Returning deleted participant: {}", participant);
        return participant;
    }

    @Override
    public Participant update(Participant entity) {
        logger.traceEntry("Updating participant with id: {}", entity.getId());

        String query = "UPDATE participants SET cnp = ?, team_id = ?, name = ?, race_id = ? WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setString(1, entity.getCnp());
            if (entity.getTeamId() != null) {
                pstmt.setInt(2, entity.getTeamId());
            } else {
                pstmt.setNull(2, Types.INTEGER); // Set NULL for team_id
            }
            pstmt.setString(3, entity.getName());
            pstmt.setInt(4, entity.getRaceId());
            pstmt.setInt(5, entity.getId());

            pstmt.executeUpdate();
            logger.info("Successfully updated participant with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error updating participant with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning updated participant: {}", entity.getId());
        return entity;
    }

    @Override
    public List<Participant> getParticipantsForRace(int raceId) {
        logger.traceEntry("Getting participants for race id: {}", raceId);

        List<Participant> participants = new ArrayList<>();
        String query = "SELECT * FROM participants WHERE race_id = ?";

        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, raceId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Integer id = rs.getInt("id");
                String cnp = rs.getString("cnp");
                Integer teamId = (Integer) rs.getObject("team_id"); // Can be null
                String name = rs.getString("name");
                Integer raceIdFromDb = rs.getInt("race_id");

                Participant participant = new Participant(id, cnp, name, teamId, raceIdFromDb);
                participants.add(participant);
            }

            logger.info("Retrieved {} participants for race id: {}", participants.size(), raceId);
        } catch (SQLException e) {
            logger.error("Error fetching participants for race id: {}", raceId, e);
        }

        logger.traceExit("Returning participants for race id: {}", raceId);
        return participants;
    }

    @Override
    public List<Participant> getTeamMembersForTeam(int teamId) {
        logger.traceEntry("Getting team members for team id: {}", teamId);

        List<Participant> participants = new ArrayList<>();
        String query = "SELECT * FROM participants WHERE team_id = ?";

        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, teamId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Integer id = rs.getInt("id");
                String cnp = rs.getString("cnp");
                Integer teamIdFromDb = (Integer) rs.getObject("team_id"); // Can be null
                String name = rs.getString("name");
                Integer raceId = rs.getInt("race_id");

                Participant participant = new Participant(id, cnp, name, teamIdFromDb, raceId);
                participants.add(participant);
            }

            logger.info("Retrieved {} team members for team id: {}", participants.size(), teamId);
        } catch (SQLException e) {
            logger.error("Error fetching team members for team id: {}", teamId, e);
        }

        logger.traceExit("Returning team members for team id: {}", teamId);
        return participants;
    }

    @Override
    public Integer saveNew(String cnp, String name, Integer raceId, Integer teamId) {
        logger.traceEntry("Saving new participant with cnp: {}", cnp);
        Integer generatedId = null;

        String query = "INSERT INTO participants (cnp, team_id, name, race_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query, new String[] {"id"})) {

            pstmt.setString(1, cnp);
            if(teamId==null) {
                pstmt.setNull(2, Types.INTEGER);
            }else{
                pstmt.setInt(2,teamId);
            }

            pstmt.setString(3,name);
            pstmt.setInt(4,raceId);

            generatedId = pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if(rs.next()){
                generatedId = rs.getInt(1);
            }else{
                throw new SQLException("id not generated");
            }
            logger.info("Successfully saved participant with cnp: {}", cnp);
        } catch (SQLException e) {
            logger.error("Error saving participant with cnp: {}", cnp, e);
        }

        logger.traceExit("Returning saved participant with cnp: {}", cnp);
        return generatedId;
    }


    public boolean validateLogin(String username, String password) {
        String query = "SELECT * FROM admin WHERE username = ?";

        try(PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)){

            pstmt.setString(1,username);

            ResultSet rs = pstmt.executeQuery();

            if(rs.next() && rs.getString("password").equals(password)){
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }
}
