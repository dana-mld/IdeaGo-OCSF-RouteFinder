package org.example.serverSide.server.serverModel;

import java.util.Date;

public class Account  implements java.io.Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    private boolean is_active;
    private int personId;
    private String username;
    private String password;
    private String password_hash;

    public Account() {

    }

    public Account(int id, int personId, String username, String passwordHash, boolean active) {
        this.id = id;
        this.personId = personId;
        this.username = username;
        this.password_hash = passwordHash;
        this.password = passwordHash;
        this.is_active = active;
    }

    public void setPersonId(int personId) {
        this.personId = personId;
    }
public int getPersonId() {
        return this.personId;
}
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public boolean getIs_active() {
        return is_active;
    }

    public void setIs_active(boolean is_active) {
        this.is_active = is_active;
    }

    public Date getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Date created_at) {
        this.created_at = created_at;
    }

    private Date created_at;
    public Account(String username, String password, String password_hash, boolean is_active) {
        this.username = username;
        this.password = password;
        this.password_hash = password_hash;
        this.is_active = is_active;


    }


}
