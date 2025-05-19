package org.persistence.repository.jdbc;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.model.Team;
import org.persistence.TeamInterface;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class TeamRepository implements TeamInterface {

    private JdbcUtils jdbcUtils;
    private static final Logger logger = LogManager.getLogger();

    public TeamRepository(Properties props) {
        logger.info("Initializing TeamRepository with properties: {}", props);
        this.jdbcUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Team> getAll() {
        logger.traceEntry("Getting all teams");

        List<Team> teams = new ArrayList<>();
        String query = "SELECT * FROM team";

        try (Statement stmt = jdbcUtils.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Integer id = rs.getInt("id");
                String teamName = rs.getString("team_name");

                Team team = new Team(id, teamName);
                teams.add(team);
            }
            logger.info("Retrieved {} teams", teams.size());
        } catch (SQLException e) {
            logger.error("Error fetching all teams: ", e);
        }

        logger.traceExit("Returning teams list");
        return teams;
    }

    @Override
    public Team getById(Integer id) {
        logger.traceEntry("Getting team with id: {}", id);

        String query = "SELECT * FROM team WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String teamName = rs.getString("team_name");
                logger.info("Found team with id: {}", id);
                return new Team(id, teamName);
            }
        } catch (SQLException e) {
            logger.error("Error fetching team with id: {}", id, e);
        }

        logger.info("Team with id: {} not found", id);
        return null;
    }

    @Override
    public Team save(Team entity) {
        logger.traceEntry("Saving team with id: {}", entity.getId());

        String query = "INSERT INTO team (id, team_name) VALUES (?, ?)";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setInt(1, entity.getId());
            pstmt.setString(2, entity.getTeamName());
            pstmt.executeUpdate();
            logger.info("Successfully saved team with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error saving team with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning saved team with id: {}", entity.getId());
        return entity;
    }

    @Override
    public Team delete(Integer id) {
        logger.traceEntry("Deleting team with id: {}", id);

        Team team = getById(id);
        if (team != null) {
            String query = "DELETE FROM team WHERE id = ?";
            try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                logger.info("Successfully deleted team with id: {}", id);
            } catch (SQLException e) {
                logger.error("Error deleting team with id: {}", id, e);
            }
        } else {
            logger.warn("Team with id: {} not found for deletion", id);
        }

        logger.traceExit("Returning deleted team: {}", team);
        return team;
    }

    @Override
    public Team update(Team entity) {
        logger.traceEntry("Updating team with id: {}", entity.getId());

        String query = "UPDATE team SET team_name = ? WHERE id = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setString(1, entity.getTeamName());
            pstmt.setInt(2, entity.getId());
            pstmt.executeUpdate();
            logger.info("Successfully updated team with id: {}", entity.getId());
        } catch (SQLException e) {
            logger.error("Error updating team with id: {}", entity.getId(), e);
        }

        logger.traceExit("Returning updated team with id: {}", entity.getId());
        return entity;
    }

    @Override
    public Team getTeamByTeamName(String teamName) {
        logger.traceEntry("Getting team by name: {}", teamName);

        String query = "SELECT * FROM team WHERE team_name = ?";
        try (PreparedStatement pstmt = jdbcUtils.getConnection().prepareStatement(query)) {

            pstmt.setString(1, teamName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Integer id = rs.getInt("id");
                String name = rs.getString("team_name");
                logger.info("Found team with name: {}", teamName);
                return new Team(id, name);
            }
        } catch (SQLException e) {
            logger.error("Error fetching team with name: {}", teamName, e);
        }

        logger.info("Team with name: {} not found", teamName);
        return null;
    }
}
