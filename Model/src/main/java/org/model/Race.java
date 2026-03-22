package org.model;

import jakarta.persistence.Column;
import jakarta.persistence.Table;


@jakarta.persistence.Entity
@Table(name = "race")
public class Race extends Entity<Integer>{

    private String engineCapacity;
    private String raceName;

    public Race(Integer id, String engineCapacity, String raceName) {
        super(id);
        this.engineCapacity = engineCapacity;
        this.raceName = raceName;
    }

    public Race() {
    }
    @Column(name = "engineCapacity")
    public String getEngineCapacity() {
        return engineCapacity;
    }
    public void setEngineCapacity(String engineCapacity) {this.engineCapacity = engineCapacity;}

    @Column(name = "raceName")
    public String getRaceName() {
        return raceName;
    }
    public void setRaceName(String raceName) {
        this.raceName = raceName;
    }

    @Override
    public String toString() {
        return "Race{" +
                "id=" + super.getId()+ '\'' +
                "engineCapacity='" + engineCapacity + '\'' +
                ", raceName='" + raceName + '\'' +
                '}';
    }
}


