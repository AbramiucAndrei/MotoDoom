package org.services;

public interface ObserverInterface {
    void adminLoggedIn(String adminUsername) throws ContestException;
    void newParticipantRegistered(String participantName) throws ContestException;
}
