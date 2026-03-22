package org.services.notification;

import org.model.Race;
import org.services.websockets.ContestWebsocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ContestWebSocketNotification implements ContestNotificationService{

    @Autowired
    private ContestWebsocketHandler webSocketHandler;

    public ContestWebSocketNotification(){
        System.out.println("creating ContestWebSocketNotification");
    }

    @Override
    public void racesUpdated(Race[] races) {
        webSocketHandler.sendRacesAll(races);
    }
}
