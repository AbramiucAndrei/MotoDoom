package org.persistence.repository.hiber;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.model.Race;
import org.persistence.RaceInterface;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;


@Component
public class RaceRepositoryHiber implements RaceInterface {

    public RaceRepositoryHiber(){
    }

    @Override
    public List<Race> getRacesByEngineCapacity(String engineCapacity) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Race where engineCapacity = :capacity", Race.class)
                    .setParameter("capacity", engineCapacity)
                    .getResultList();
        }
    }

    @Override
    public Integer getNumberOfParticipants(Integer raceId) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Object result = session.createNativeQuery(
                            "SELECT COUNT(*) FROM participants WHERE race_id = ?")
                    .setParameter(1, raceId)
                    .getSingleResult();

            if (result instanceof Number) {
                return ((Number) result).intValue();
            }
            return 0;
        }
    }

    @Override
    public String getRaceCapacityById(Integer raceId) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("select engineCapacity from Race where id = :id", String.class)
                    .setParameter("id", raceId)
                    .uniqueResult();
        }
    }

    @Override
    public Iterable<Race> getAll() {
        try(Session session = HibernateUtils.getSessionFactory().openSession()){
            return session.createQuery("from Race",Race.class).getResultList();
        }
    }

    @Override
    public Race getById(Integer id) {
        try(Session session = HibernateUtils.getSessionFactory().openSession()){
            return session.createSelectionQuery("from Race where id=:idR", Race.class)
                    .setParameter("idR",id)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Race save(Race entity) {
        HibernateUtils.getSessionFactory().inTransaction(
                session -> {session.persist(entity);}
        );
        return entity;
    }

    @Override
    public Race delete(Integer id) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Race race = session.get(Race.class, id);

            if (race != null) {
                session.remove(race);
                session.flush();
            }else{
                throw new RuntimeException("race doesn't exist");
            }

            tx.commit();
            return race;
        }
    }


    @Override
    public Race update(Race entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> {
            if(!Objects.isNull(session.find(Race.class,entity.getId()))){
                session.merge(entity);
                session.flush();
            }
        });
        return entity;
    }
}
