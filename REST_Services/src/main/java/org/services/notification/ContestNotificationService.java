package org.services.notification;

import org.model.Race;

public interface ContestNotificationService {
    public void racesUpdated(Race[] races);
}
