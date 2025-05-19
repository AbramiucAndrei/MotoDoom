package org.persistence;


import org.model.Entity;

public interface Repository <idType, T extends Entity<idType>> {
    Iterable<T> getAll();

    T getById(idType id);

    T save(T entity);

    T delete(idType id);

    T update(T entity);
}
