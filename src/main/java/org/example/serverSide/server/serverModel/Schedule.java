package org.example.serverSide.server.serverModel;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Schedule implements java.io.Serializable{
    private static final long serialVersionUID = 1L;

    private int scheduleId;
    private int routeId;
    private int transportId;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;

    public Schedule(int scheduleId,
                    int routeId,
                    int transportId,
                    LocalDateTime departureTime,
                    LocalDateTime arrivalTime,
                    BigDecimal price) {
        this.scheduleId = scheduleId;
        this.routeId = routeId;
        this.transportId = transportId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
    }

    public Schedule(int routeId,
                    int transportId,
                    LocalDateTime departureTime,
                    LocalDateTime arrivalTime,
                    BigDecimal price) {
        this.routeId = routeId;
        this.transportId = transportId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public int getRouteId() {
        return routeId;
    }

    public int getTransportId() {
        return transportId;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Object getId() {
        return scheduleId;
    }

    public String getOrigin() {
        return null;
    }


    public void setId(int anInt) {
        this.scheduleId = anInt;
    }
}
