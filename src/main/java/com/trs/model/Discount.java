package com.trs.model;

import java.sql.Date;

public class Discount {
    private int discountId;
    private String code;
    private double percentage;
    private Date expiryDate;

    public Discount() {
    }

    public Discount(int discountId, String code, double percentage, Date expiryDate) {
        this.discountId = discountId;
        this.code = code;
        this.percentage = percentage;
        this.expiryDate = expiryDate;
    }

    // Getters and Setters
    public int getDiscountId() {
        return discountId;
    }

    public void setDiscountId(int discountId) {
        this.discountId = discountId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }
}
