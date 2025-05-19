package org.network.rpcprotocol;

import org.model.Admin;
import org.model.Participant;
import org.model.Race;
import org.model.Team;

import org.services.ContestException;
import org.services.ObserverInterface;
import org.services.ServiceInterface;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.List;
import java.util.Map;


public class ChatClientRpcReflectionWorker implements Runnable, ObserverInterface {
    private ServiceInterface server;
    private Socket connection;

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(ChatClientRpcReflectionWorker.class);

    public ChatClientRpcReflectionWorker(ServiceInterface server, Socket connection) {
        this.server = server;
        this.connection = connection;
        try{
            output=new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input=new ObjectInputStream(connection.getInputStream());
            connected=true;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    public void run() {
        while(connected){
            try {
                Object request=input.readObject();
                Response response=handleRequest((Request)request);
                if (response!=null){
                    sendResponse(response);
                }
            } catch (IOException|ClassNotFoundException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error "+e);
        }
    }



    private static Response okResponse=new Response.Builder().type(ResponseType.OK).build();

    private Response handleRequest(Request request){
        Response response=null;
        String handlerName="handle"+(request).type();
        logger.debug("HandlerName "+handlerName);
        try {
            Method method=this.getClass().getDeclaredMethod(handlerName, Request.class);
            response=(Response)method.invoke(this,request);
            logger.debug("Method "+handlerName+ " invoked");
        } catch (NoSuchMethodException|InvocationTargetException|IllegalAccessException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

        return response;
    }

    private Response handleREGISTER_PARTICIPANT(Request request) {
        logger.debug("Register request ..."+request.type());

        Participant participant = (Participant) request.data();

        try {
            Integer generatedId = server.registerParticipant(participant.getCnp(),participant.getName(), participant.getRaceId(), participant.getTeamId());

            if(generatedId!=null){
                return new Response.Builder().type(ResponseType.OK).data(generatedId).build();
            }
            else{
                throw new ContestException("Participant was not registered!");
            }
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_RACES_BY_CAPACITY(Request request) {
        try{
            Map<String, List<Race>> races = server.getRacesByCapacity();

            return new Response.Builder().type(ResponseType.OK).data(races).build();
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_NUMBER_OF_RACE_PARTICIPANTS(Request request) {
        Race race = (Race) request.data();

        try{
            Integer nOfRaceParticipants = server.getNumberOfRaceParticipants(race);

            return new Response.Builder().type(ResponseType.OK).data(nOfRaceParticipants).build();

        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_ALL_TEAMS(Request request) {
        try{
            List<Team> allTeams= server.getAllTeams();

            return new Response.Builder().type(ResponseType.OK).data(allTeams).build();
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_TEAM_BY_NAME(Request request) {
        String teamName  = (String) request.data();

        try{
            Team team = server.getTeamByName(teamName);

            return new Response.Builder().type(ResponseType.OK).data(team).build();
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_TEAM_MEMBERS(Request request) {
        Team team  = (Team) request.data();

        try{
            List<Participant> allMembers= server.getTeamMembers(team);
            return new Response.Builder().type(ResponseType.OK).data(allMembers).build();
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_RACE_CAPACITY(Request request) {
        Integer raceId = (Integer) request.data();

        try{
            String raceCapacity = server.getRaceCapacity(raceId);

            return new Response.Builder().type(ResponseType.OK).data(raceCapacity).build();
        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleGET_ALL_RACES(Request request) {
        try{
            List<Race> allRaces= server.getAllRaces();
            return new Response.Builder().type(ResponseType.OK).data(allRaces).build();

        } catch (ContestException e) {
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleLOGIN(Request request) {
        logger.debug("Login request ..."+request.type());
        Admin admin = (Admin) request.data();
        try {
            boolean successfull = server.validateLogin(admin.getUsername(),admin.getPassword(), this);

            if(successfull){
                return okResponse;
            }
            else{
                throw new ContestException("Loggin was not successfull");
            }
        } catch (ContestException e) {
            connected=false;
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private void sendResponse(Response response) throws IOException{
        logger.debug("sending response {}",response);
        synchronized (output) {
            output.writeObject(response);
            output.flush();
        }
    }

    @Override
    public void adminLoggedIn(String adminUsername) throws ContestException {
        Response resp=new Response.Builder().type(ResponseType.ADMIN_LOGGED_IN).data(adminUsername).build();
        logger.debug("Admin logged in (worker)" + adminUsername);
        try {
            sendResponse(resp);
        } catch (IOException e) {
            throw new ContestException("Sending error: "+e);
        }
    }

    @Override
    public void newParticipantRegistered(String participantName) throws ContestException {
        Response resp=new Response.Builder().type(ResponseType.NEW_PARTICIPANT_REGISTERED).data(participantName).build();
        logger.debug("New participant registered (worker)" + participantName);
        try {
            sendResponse(resp);
        } catch (IOException e) {
            throw new ContestException("Sending error: "+e);
        }
    }
}
