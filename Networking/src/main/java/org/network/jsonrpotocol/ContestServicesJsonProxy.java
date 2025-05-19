package org.network.jsonrpotocol;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.sun.nio.sctp.SendFailedNotification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.model.Admin;
import org.model.Participant;
import org.model.Race;
import org.model.Team;

import org.network.rpcprotocol.Request;
import org.network.rpcprotocol.RequestType;
import org.network.rpcprotocol.ResponseType;
import org.services.ContestException;
import org.services.ObserverInterface;
import org.services.ServiceInterface;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

public class ContestServicesJsonProxy implements ServiceInterface {

    private String host;
    private int port;

    private static Logger logger = LogManager.getLogger(ContestServicesJsonProxy.class);

    private ObserverInterface client;

    private BufferedWriter output;
    private BufferedReader input;
    private ObjectMapper mapper;
    private Socket connection;

    private BlockingQueue<JsonResponse> qresponses;
    private volatile boolean finished;

    public ContestServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;

        qresponses= new LinkedBlockingDeque<>();
    }

    private void closeConnection() {
        logger.debug("Closing connection");
        finished=true;
        try {
            input.close();
            output.close();
            connection.close();
            client=null;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

    }

    private void sendRequest(JsonRequest request)throws ContestException {
        logger.debug("Sending request {} ",request);
        try {
            String jsonRequest = mapper.writeValueAsString(request);
            output.write(jsonRequest + "\n");
            output.flush();
        } catch (IOException e) {
            throw new ContestException("Error sending object "+e);
        }

    }

    private JsonResponse readResponse() throws ContestException {
        JsonResponse response=null;
        try{
            response=qresponses.take();
        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
        return response;
    }
    private void initializeConnection() throws ContestException {
        try {
            this.connection=new Socket(host,port);
            this.output = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), "UTF-8"));
            output.flush();
            this.input = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
            finished=false;
            this.mapper = new ObjectMapper();
            this.mapper.setPropertyNamingStrategy(new PropertyNamingStrategies.UpperCamelCaseStrategy());
            startReader();
        } catch (IOException e) {
            logger.error("Error initializing connection "+e);
            logger.error(e.getStackTrace());
        }
    }
    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }
    private void handleUpdate(JsonResponse response){
        if (response.getType()== ResponseType.ADMIN_LOGGED_IN){
            //User friend= DTOUtils.getFromDTO((UserDTO) response.data());
            String adminUsername = response.getResponseString();
            //DE REVAZUT
            logger.debug("Admin logged in " + adminUsername);
            try {
                client.adminLoggedIn(adminUsername);
            } catch (ContestException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }

        if (response.getType()== ResponseType.NEW_PARTICIPANT_REGISTERED){
            //Message message= DTOUtils.getFromDTO((MessageDTO)response.data());
            String participantName = response.getResponseString();
            try {
                client.newParticipantRegistered(participantName);
            } catch (ContestException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
    }
    private boolean isUpdate(JsonResponse response){
        return response.getType()== ResponseType.ADMIN_LOGGED_IN || response.getType()==ResponseType.NEW_PARTICIPANT_REGISTERED;
    }

    private class ReaderThread implements Runnable{
        public void run() {
            while(!finished){
                try {
                    String stringJsonResponse = input.readLine();
                    logger.debug("string response received : "+ stringJsonResponse);
                    System.out.println("string response received : "+ stringJsonResponse);
                    JsonResponse response = mapper.readValue(stringJsonResponse,JsonResponse.class);
                    logger.debug("response received "+response);
                    System.out.println("response received "+response);
                    if (isUpdate(response)){
                        handleUpdate(response);
                    }else{
                        try {
                            qresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                    }
                } catch (IOException e) {
                    logger.error("Reader Thread error : "+e);
                }
            }
        }
    }


    @Override
    public Map<String, List<Race>> getRacesByCapacity() throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_RACES_BY_CAPACITY);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getRacesMap();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public Integer getNumberOfRaceParticipants(Race race) throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_NUMBER_OF_RACE_PARTICIPANTS);
        req.setRequestRace(race);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getResponseInteger();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public List<Team> getAllTeams() throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_ALL_TEAMS);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getTeams();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public Team getTeamByName(String teamName) throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_TEAM_BY_NAME);
        req.setTeamName(teamName);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getResponseTeam();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public List<Participant> getTeamMembers(Team team) throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_TEAM_MEMBERS);
        req.setRequestTeam(team);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getParticipants();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public String getRaceCapacity(Integer raceId) throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_RACE_CAPACITY);
        req.setRaceId(raceId);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getResponseString();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public List<Race> getAllRaces() throws ContestException {
        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.GET_ALL_RACES);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            return response.getRaces();
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return null;
        }
    }

    @Override
    public Integer registerParticipant(String cnp, String name, Integer raceId, Integer teamId) throws ContestException {
        Integer generatedId = null;
        Participant participant = null;
        if(teamId==-1){
            participant = new Participant(-1,cnp,name,null,raceId);
        }else{
            participant = new Participant(-1,cnp,name,teamId,raceId);
        }

        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.REGISTER_PARTICIPANT);
        req.setRequestParticipant(participant);

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ContestException(err);
        }
        else{
            return response.getResponseInteger();
        }
    }

    @Override
    public boolean validateLogin(String username, String password, ObserverInterface client) throws ContestException {
        initializeConnection();

        JsonRequest req = new JsonRequest();
        req.setRequestType(RequestType.LOGIN);
        req.setRequestAdmin(new Admin(-1,username,password));

        sendRequest(req);

        JsonResponse response = readResponse();

        if(response.getType() == ResponseType.OK){
            this.client = client;
            return true;
        }
        else if(response.getType()==ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            //throw new ContestException(err);
            return false;
        }
        else{
            return false;
        }
    }
}
