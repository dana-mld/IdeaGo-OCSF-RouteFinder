package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.sql.Time;


public class Transport implements java.io.Serializable{
    private static final long serialVersionUID = 1L;

    private int transportId;
    private int typeId;
    private String provider;
    private int capacity;

    public Transport(int transportId, int typeId, String provider, int capacity) {
        this.transportId = transportId;
        this.typeId = typeId;
        this.provider = provider;
        this.capacity = capacity;
    }

    // constructor for inserts (no id yet)
    public Transport(int typeId, String provider, int capacity) {
        this.typeId = typeId;
        this.provider = provider;
        this.capacity = capacity;
    }

    public int getTransportId() {
        return transportId;
    }

    public int getTypeId() {
        return typeId;
    }

    public String getProvider() {
        return provider;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
