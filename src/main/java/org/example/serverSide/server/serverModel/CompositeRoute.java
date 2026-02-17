package org.example.serverSide.server.serverModel;

// CompositeRoute.java

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CompositeRoute implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<ScheduleWithRoute> legs;
    private BigDecimal totalPrice;
    private long totalDuration; // in minutes

    public CompositeRoute(){

    }
    public CompositeRoute(List<ScheduleWithRoute> legs) {
        this.legs = legs;
        calculateTotals();
    }

    private void calculateTotals() {
        this.totalPrice = BigDecimal.ZERO;
        for (ScheduleWithRoute leg : legs) {
            totalPrice = totalPrice.add(leg.getPrice());
        }

        if (!legs.isEmpty()) {
            LocalDateTime start = legs.get(0).getDepartureTime();
            LocalDateTime end = legs.get(legs.size() - 1).getArrivalTime();
            this.totalDuration = ChronoUnit.MINUTES.between(start, end);
        }
    }

    // Getters
    public List<ScheduleWithRoute> getLegs() { return legs; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public long getTotalDuration() { return totalDuration; }
    public int getNumberOfLegs() { return legs.size(); }

    @Override
    public String toString() {
        return "CompositeRoute{" +
                "legs=" + legs.size() +
                ", totalPrice=" + totalPrice +
                ", totalDuration=" + totalDuration + " minutes" +
                '}';
    }
}