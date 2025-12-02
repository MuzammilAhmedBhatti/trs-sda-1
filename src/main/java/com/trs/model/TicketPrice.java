package com.trs.model;

import java.sql.Date;

public class TicketPrice {
    private int priceId;
    private double basePrice;
    private int experienceId;
    private Date effectiveDate;

    public TicketPrice() {
    }

    public TicketPrice(int priceId, double basePrice, int experienceId, Date effectiveDate) {
        this.priceId = priceId;
        this.basePrice = basePrice;
        this.experienceId = experienceId;
        this.effectiveDate = effectiveDate;
    }

    public int getPriceId() {
        return priceId;
    }

    public void setPriceId(int priceId) {
        this.priceId = priceId;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public int getExperienceId() {
        return experienceId;
    }

    public void setExperienceId(int experienceId) {
        this.experienceId = experienceId;
    }

    public Date getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(Date effectiveDate) {
        this.effectiveDate = effectiveDate;
    }
}
