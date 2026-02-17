package org.example.serverSide.server.serverModel;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ScheduleWithRoute implements java.io.Serializable{
    private static final long serialVersionUID = 1L;

    private final int scheduleId;
    private final int transportId;
    private final LocalDateTime departureTime;
    private final LocalDateTime arrivalTime;
    private final BigDecimal price;
    private final String origin;
    private final String destination;
    private int route_id;

    public ScheduleWithRoute(int scheduleId, int transportId,
                             LocalDateTime departureTime, LocalDateTime arrivalTime,
                             BigDecimal price, String origin, String destination, int route_id) {
        this.scheduleId = scheduleId;
        this.transportId = transportId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.origin = origin;
        this.destination = destination;
        this.route_id = route_id;
    }

    public int getScheduleId() { return scheduleId; }
    public int getTransportId() { return transportId; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public BigDecimal getPrice() { return price; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }


}
