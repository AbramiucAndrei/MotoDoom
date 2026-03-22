package org.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.io.Serializable;

import static jakarta.persistence.GenerationType.IDENTITY;

@MappedSuperclass
public class Entity <idType> implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private idType id;

    public Entity(idType id) {
        this.id = id;
    }

    public Entity() {
    }

    public idType getId() {
        return id;
    }
}
