package org.server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.network.utils.AbstractServer;
import org.network.utils.ContestRpcConcurrentServer;
import org.network.utils.ServerException;
import org.persistence.RaceInterface;
import org.persistence.TeamInterface;
import org.persistence.repository.jdbc.ParticipantRepository;
import org.persistence.repository.jdbc.RaceRepository;
import org.persistence.repository.jdbc.TeamRepository;

import org.persistence.repository.hiber.RaceRepositoryHiber;
import org.persistence.repository.hiber.TeamRepositoryHiber;
import org.services.ServiceInterface;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartRpcServer {
    private static int defaultPort=55555;
    private static Logger logger = LogManager.getLogger(StartRpcServer.class);
    public static void main(String[] args) {
        // UserRepository userRepo=new UserRepositoryMock();
        Properties serverProps=new Properties();
        try {
            serverProps.load(StartRpcServer.class.getResourceAsStream("/contestserver.properties"));
            logger.info("Server properties set {}",serverProps);
           // serverProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find contestserver.properties "+e);
            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
            return;
        }

        ParticipantRepository participantRepository = new ParticipantRepository(serverProps);
        //RaceInteface raceRepository = new RaceRepository(serverProps);
        RaceInterface raceRepository = new RaceRepositoryHiber();

        //TeamInterface teamRepository = new TeamRepository(serverProps);
        TeamInterface teamRepository = new TeamRepositoryHiber();

        ServiceInterface serviceImpl = new ServiceImpl(participantRepository,teamRepository,raceRepository);

        int chatServerPort=defaultPort;
        try {
            chatServerPort = Integer.parseInt(serverProps.getProperty("contest.server.port"));
        }catch (NumberFormatException nef){
            logger.error("Wrong  Port Number"+nef.getMessage());
            logger.debug("Using default port "+defaultPort);
        }

        logger.debug("Starting server on port: "+chatServerPort);
        AbstractServer server = new ContestRpcConcurrentServer(chatServerPort, serviceImpl);

        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server" + e.getMessage());
        }finally {
            try {
                server.stop();
            }catch(ServerException e){
                logger.error("Error stopping server "+e.getMessage());
            }
        }
    }
}
