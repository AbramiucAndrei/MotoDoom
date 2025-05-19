package org.model;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Admin extends Entity<Integer>{
    private String username;

    private String password;

    public Admin(Integer id, String username, String password) {
        super(id);
        this.username = username;
        this.password = password;
    }

    public Admin() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
