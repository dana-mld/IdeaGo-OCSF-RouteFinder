package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.math.BigDecimal;

public class Discount implements Serializable {
    private static final long serialVersionUID = 1L;

    private int discountId;
    private String discountType;
    private BigDecimal percent;
    private String conditions;
    private boolean active;

    public Discount(int discountId, String discountType, BigDecimal percent, String conditions, boolean active) {
        this.discountId = discountId;
        this.discountType = discountType;
        this.percent = percent;
        this.conditions = conditions;
        this.active = active;
    }

    public Discount(String discountType, BigDecimal percent, String conditions, boolean active) {
        this(0, discountType, percent, conditions, active);
    }

    public int getDiscountId() { return discountId; }
    public String getDiscountType() { return discountType; }
    public BigDecimal getPercent() { return percent; }
    public String getConditions() { return conditions; }
    public boolean isActive() { return active; }
}