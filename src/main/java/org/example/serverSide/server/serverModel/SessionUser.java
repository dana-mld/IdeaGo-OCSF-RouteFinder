package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.util.Set;

public class SessionUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private int accountId;
    private int personId;
    private String name;
    private Role roles;

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getPersonId() {
        return personId;
    }

    public void setPersonId(int personId) {
        this.personId = personId;
    }

    public Role getRoles() {
        return roles;
    }

    public void setRoles(Role roles) {
        this.roles = roles;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SessionUser(int accountId, int personId, String name, Role roles) {

        this.accountId = accountId;
        this.personId = personId;
        this.name = name;
        this.roles = roles;

    }

    public boolean hasRole(Role role) {
        return roles.equals(role);
    }
}
