package com.trs.model;

import java.sql.Date;

public class PromoCode {
    private int promoId;
    private String code;
    private double discountPercent;
    private boolean isActive;
    private Date createdDate;

    public PromoCode() {
    }

    public PromoCode(int promoId, String code, double discountPercent, boolean isActive, Date createdDate) {
        this.promoId = promoId;
        this.code = code;
        this.discountPercent = discountPercent;
        this.isActive = isActive;
        this.createdDate = createdDate;
    }

    public int getPromoId() {
        return promoId;
    }

    public void setPromoId(int promoId) {
        this.promoId = promoId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
}
