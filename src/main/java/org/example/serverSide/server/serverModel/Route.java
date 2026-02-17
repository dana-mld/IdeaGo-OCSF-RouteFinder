package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.math.BigDecimal;

public class Route implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer routeId;
    private String origin;
    private String destination;
    private BigDecimal distanceKm;

    // Constructors
    public Route() {}

    public Route(Integer routeId, String origin, String destination, BigDecimal distanceKm) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.distanceKm = distanceKm;
    }

    // Getters and setters
    public Integer getRouteId() { return routeId; }
    public void setRouteId(Integer routeId) { this.routeId = routeId; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    @Override
    public String toString() {
        return "Route{" +
                "routeId=" + routeId +
                ", origin='" + origin + '\'' +
                ", destination='" + destination + '\'' +
                ", distanceKm=" + distanceKm +
                '}';
    }
}