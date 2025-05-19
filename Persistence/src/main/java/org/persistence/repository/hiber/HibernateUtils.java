package org.persistence.repository.hiber;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.model.Entity;
import org.model.Race;
import org.model.Team;

public class HibernateUtils {

    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory(){
        if ((sessionFactory==null)||(sessionFactory.isClosed()))
            sessionFactory=createNewSessionFactory();
        return sessionFactory;
    }

    private static  SessionFactory createNewSessionFactory(){
        sessionFactory = new Configuration()
                .addAnnotatedClass(Entity.class)
                .addAnnotatedClass(Race.class)
                .addAnnotatedClass(Team.class)
                .buildSessionFactory();
        return sessionFactory;
    }

    public static  void closeSessionFactory(){
        if (sessionFactory!=null)
            sessionFactory.close();
    }
}
