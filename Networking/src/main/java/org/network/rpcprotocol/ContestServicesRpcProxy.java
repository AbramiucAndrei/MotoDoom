package org.network.rpcprotocol;

import org.model.Admin;
import org.model.Participant;
import org.model.Race;
import org.model.Team;
import org.model.Admin;
import org.services.ObserverInterface;
import org.services.ServiceInterface;
import org.services.ContestException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class ContestServicesRpcProxy implements ServiceInterface {
    private String host;
    private int port;

    private static Logger logger = LogManager.getLogger(ContestServicesRpcProxy.class);

    private ObserverInterface client;

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;
    public ContestServicesRpcProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses=new LinkedBlockingQueue<Response>();
    }

    ///
    private void handleUpdate(Response response){
        if (response.type()== ResponseType.ADMIN_LOGGED_IN){
            //User friend= DTOUtils.getFromDTO((UserDTO) response.data());
            String adminUsername = (String) response.data();
            //DE REVAZUT
            logger.debug("Admin logged in " + adminUsername);
            try {
                client.adminLoggedIn(adminUsername);
            } catch (ContestException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }

        if (response.type()== ResponseType.NEW_PARTICIPANT_REGISTERED){
            //Message message= DTOUtils.getFromDTO((MessageDTO)response.data());
            String participantName = (String)response.data();
            try {
                client.newParticipantRegistered(participantName);
            } catch (ContestException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
    }
    ///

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

    private void sendRequest(Request request)throws ContestException {
        logger.debug("Sending request {} ",request);
        try {
            output.writeObject(request);
            output.flush();
        } catch (IOException e) {
            throw new ContestException("Error sending object "+e);
        }

    }

    private Response readResponse() throws ContestException {
        Response response=null;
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
            connection=new Socket(host,port);
            output=new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input=new ObjectInputStream(connection.getInputStream());
            finished=false;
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

    ///
    private boolean isUpdate(Response response){
        return response.type()== ResponseType.ADMIN_LOGGED_IN || response.type()==ResponseType.NEW_PARTICIPANT_REGISTERED;
    }

    @Override
    public Map<String, List<Race>> getRacesByCapacity() throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_RACES_BY_CAPACITY).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (Map<String, List<Race>>) response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public Integer getNumberOfRaceParticipants(Race race) throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_NUMBER_OF_RACE_PARTICIPANTS).data(race).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (Integer) response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public List<Team> getAllTeams() throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_ALL_TEAMS).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (List<Team>)response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public Team getTeamByName(String teamName) throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_TEAM_BY_NAME).data(teamName).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (Team)response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public List<Participant> getTeamMembers(Team team) throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_TEAM_MEMBERS).data(team).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (List<Participant>)response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public String getRaceCapacity(Integer raceId) throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_RACE_CAPACITY).data(raceId).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (String)response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
    }

    @Override
    public List<Race> getAllRaces() throws ContestException {
        Request req = new Request.Builder().type(RequestType.GET_ALL_RACES).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type() == ResponseType.OK){
            return (List<Race>)response.data();
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            throw new ContestException(err);
        }
        return null;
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
        Request req = new Request.Builder().type(RequestType.REGISTER_PARTICIPANT).data(participant).build();

        sendRequest(req);

        Response response = readResponse();

        if(response.type()==ResponseType.ERROR){
            if (response.type()== ResponseType.ERROR){
                String err=response.data().toString();
                throw new ContestException(err);
            }
        }
        return (Integer) response.data();
    }

    @Override
    public boolean validateLogin(String username, String password,ObserverInterface client) throws ContestException {
        initializeConnection();
        Request req = new Request.Builder().type(RequestType.LOGIN).data(new Admin(-1,username,password)).build();
        sendRequest(req);
        Response response = readResponse();
        if(response.type() == ResponseType.OK){
            this.client=client;
            return true;
        }
        if(response.type()==ResponseType.ERROR){
            String err = response.data().toString();
            closeConnection();
            //throw new ContestException(err);
            return false;
        }
        return false;
    }
    ///

    private class ReaderThread implements Runnable{
        public void run() {
            while(!finished){
                try {
                    Object response=input.readObject();
                    logger.debug("response received "+response);
                    if (isUpdate((Response)response)){
                        handleUpdate((Response)response);
                    }else{
                        try {
                            qresponses.put((Response)response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                    }
                } catch (IOException|ClassNotFoundException e) {
                    logger.error("Reading error "+e);
                }
            }
        }
    }
}
