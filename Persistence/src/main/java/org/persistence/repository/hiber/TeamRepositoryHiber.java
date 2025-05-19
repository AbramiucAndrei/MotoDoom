package org.persistence.repository.hiber;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.model.Team;
import org.persistence.TeamInterface;

import java.util.Objects;

public class TeamRepositoryHiber implements TeamInterface {
    @Override
    public Team getTeamByTeamName(String teamName) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Team where teamName = :teamName", Team.class)
                    .setParameter("teamName", teamName)
                    .uniqueResult();
        }
    }


    @Override
    public Iterable<Team> getAll() {
        try(Session session = HibernateUtils.getSessionFactory().openSession()){
            return session.createQuery("from Team", Team.class).getResultList();
        }
    }

    @Override
    public Team getById(Integer id) {
        try(Session session = HibernateUtils.getSessionFactory().openSession()){
            return session.createSelectionQuery("from Team where id=:idT", Team.class)
                    .setParameter("idT",id)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Team save(Team entity) {
        HibernateUtils.getSessionFactory().inTransaction(
                session -> {session.persist(entity);}
        );
        return entity;
    }

    @Override
    public Team delete(Integer id) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Team team = session.get(Team.class, id);

            if (team != null) {
                session.remove(team);
                session.flush();
            }

            tx.commit();
            return team;
        }
    }

    @Override
    public Team update(Team entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> {
            if(!Objects.isNull(session.find(Team.class,entity.getId()))){
                session.merge(entity);
                session.flush();
            }
        });
        return entity;
    }
}
