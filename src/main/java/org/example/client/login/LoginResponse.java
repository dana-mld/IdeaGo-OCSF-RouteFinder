package org.example.client.login;

import org.example.serverSide.server.serverModel.Person;
import org.example.serverSide.server.serverModel.SessionUser;

import java.io.Serializable;

public class LoginResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final SessionUser user;

    public LoginResponse(boolean success, String message, SessionUser user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public SessionUser getUser() { return user; }
}