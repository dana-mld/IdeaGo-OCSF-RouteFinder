package org.example.serverSide.server.serverModel;


import java.io.Serializable;

public class ServerResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private String typeOfResponse;

    private Object data;

    public ServerResponse(String action, Object data) {
        this.typeOfResponse = action;
        this.data = data;
    }

    public String getAction() { return typeOfResponse; }
    public Object getData() { return data; }

    public Object getType() {
        return typeOfResponse;
    }
}