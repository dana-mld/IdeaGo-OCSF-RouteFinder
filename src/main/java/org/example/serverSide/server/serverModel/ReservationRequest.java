package org.example.serverSide.server.serverModel;

import java.io.Serializable;

public class ReservationRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int scheduleId;
    private int passengerCount;
    private String travelClass;

    public ReservationRequest(int scheduleId, int passengerCount, String travelClass) {
        this.scheduleId = scheduleId;
        this.passengerCount = passengerCount;
        this.travelClass = travelClass;
    }

    public int getScheduleId() { return scheduleId; }
    public int getPassengerCount() { return passengerCount; }
    public String getTravelClass() { return travelClass; }
}