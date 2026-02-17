package org.example.serverSide.server.serverModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RouteSegment {
    private int scheduleId;
    private int transportId;
    private int routeId;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;
    private String origin;
    private String destination;
    private String originStop;
    private String destinationStop;
    private int originStopOrder;
    private int destinationStopOrder;

    public RouteSegment(int scheduleId, int transportId, int routeId,
                        LocalDateTime departureTime, LocalDateTime arrivalTime,
                        BigDecimal price, String origin, String destination,
                        String originStop, String destinationStop,
                        int originStopOrder, int destinationStopOrder) {
        this.scheduleId = scheduleId;
        this.transportId = transportId;
        this.routeId = routeId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.origin = origin;
        this.destination = destination;
        this.originStop = originStop;
        this.destinationStop = destinationStop;
        this.originStopOrder = originStopOrder;
        this.destinationStopOrder = destinationStopOrder;
    }

    // Fixed Getters
    public String getOriginStop() { return originStop; }
    public String getDestinationStop() { return destinationStop; }
    public int getOriginStopOrder() { return originStopOrder; }
    public int getDestinationStopOrder() { return destinationStopOrder; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public int getRouteId() { return routeId; }
    public BigDecimal getPrice() { return price; }
}