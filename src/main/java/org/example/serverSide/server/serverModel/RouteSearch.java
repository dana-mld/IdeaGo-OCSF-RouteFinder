package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.security.Timestamp;
import java.time.LocalDateTime;

public class RouteSearch implements Serializable {
    private static final long serialVersionUID = 1L;

    private String origin;
    private String destination;
    private LocalDateTime departureAfter;
    private LocalDateTime departureBefore;
    private LocalDateTime arrivalAfter;
    private LocalDateTime arrivalBefore;
    public boolean directOnly;
    public boolean showMultiLeg;
    private LocalDateTime localDateTime;
    private int minutesBetween;
    private int maxLegs;


    public RouteSearch(String origin, String destination, LocalDateTime departureAfter, LocalDateTime departureBefore, LocalDateTime arrivalAfter, LocalDateTime arrivalBefore) {
        this.origin = origin;
        this.destination = destination;
        this.departureAfter = departureAfter;
        this.departureBefore = departureBefore;
        this.arrivalAfter = arrivalAfter;
        this.arrivalBefore = arrivalBefore;
    }

    public RouteSearch(String from, String to, LocalDateTime departureAfter, LocalDateTime localDateTime, boolean directOnly, boolean showMultiLeg) {
        this.origin = from;
        this.destination = to;
        this.departureAfter = departureAfter;
        this.localDateTime = localDateTime;
        this.directOnly = directOnly;
        this.showMultiLeg = showMultiLeg;
    }

    public RouteSearch(String from, String to, LocalDateTime departureAfter, LocalDateTime now, boolean directOnly, boolean showMultiLeg, int maxLegs, int maxMin) {
        this.origin = from;
        this.destination = to;
        this.departureAfter = departureAfter;
        this.localDateTime = now;
        this.directOnly = directOnly;
        this.showMultiLeg = showMultiLeg;
        this.maxLegs = maxLegs;
        this.minutesBetween = maxMin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureAfter() {
        return departureAfter;
    }

    public void setDepartureAfter(LocalDateTime departureAfter) {
        this.departureAfter = departureAfter;
    }

    public LocalDateTime getDepartureBefore() {
        return departureBefore;
    }

    public void setDepartureBefore(LocalDateTime departureBefore) {
        this.departureBefore = departureBefore;
    }

    public LocalDateTime getArrivalAfter() {
        return arrivalAfter;
    }

    public void setArrivalAfter(LocalDateTime arrivalAfter) {
        this.arrivalAfter = arrivalAfter;
    }

    public LocalDateTime getArrivalBefore() {
        return arrivalBefore;
    }

    public void setArrivalBefore(LocalDateTime arrivalBefore) {
        this.arrivalBefore = arrivalBefore;
    }

    public String getOrigin() {
        return origin;
    }

    public LocalDateTime getLocal() {
        return localDateTime;
    }

    public int getMaxLegs() {
        return maxLegs;
    }
    public void setMaxLegs(int maxLegs) {
        this.maxLegs = maxLegs;
    }
    public int getMinutesBetween() {
        return minutesBetween;
    }
}
