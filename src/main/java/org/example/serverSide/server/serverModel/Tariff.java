package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Tariff implements Serializable {
    private static final long serialVersionUID = 1L;

    private int tariffId;
    private int routeId;
    private String travelClass;
    private BigDecimal basePrice;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private boolean active;

    public Tariff(int tariffId, int routeId, String travelClass, BigDecimal basePrice,
                  LocalDateTime validFrom, LocalDateTime validTo, boolean active) {
        this.tariffId = tariffId;
        this.routeId = routeId;
        this.travelClass = travelClass;
        this.basePrice = basePrice;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.active = active;
    }

    public Tariff(int routeId, String travelClass, BigDecimal basePrice,
                  LocalDateTime validFrom, LocalDateTime validTo, boolean active) {
        this(0, routeId, travelClass, basePrice, validFrom, validTo, active);
    }

    public int getTariffId() { return tariffId; }
    public int getRouteId() { return routeId; }
    public String getTravelClass() { return travelClass; }
    public BigDecimal getBasePrice() { return basePrice; }
    public LocalDateTime getValidFrom() { return validFrom; }
    public LocalDateTime getValidTo() { return validTo; }
    public boolean isActive() { return active; }
}