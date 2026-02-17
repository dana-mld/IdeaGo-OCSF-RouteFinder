package org.example.serverSide.server.serverModel;

public class AccountWithPerson implements java.io.Serializable{
    private static final long serialVersionUID = 1L;

    private int accountId;
    private final int personId;
    private String username;
    private final String passwordHash;
    private boolean active;
    private final String name;
    private final String email;
private String role;
    public AccountWithPerson(
            int accountId,
            int personId,
            String username,
            String passwordHash,
            boolean active,
            String name,
            String email,
            String role
    ) {
        this.accountId = accountId;
        this.personId = personId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getPersonId() {
        return personId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean getActive() {
        return active;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void setUsername(String text) {
  this.username=text;
    }

    public void setActive(boolean selected) {
        this.active=selected;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

    public void setId(int anInt) {
        accountId=anInt;
    }
}
