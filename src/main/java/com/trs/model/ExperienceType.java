package com.trs.model;

public class ExperienceType {
    private int experienceId;
    private String experienceName;
    private double priceMultiplier;

    public ExperienceType() {
    }

    public ExperienceType(int experienceId, String experienceName, double priceMultiplier) {
        this.experienceId = experienceId;
        this.experienceName = experienceName;
        this.priceMultiplier = priceMultiplier;
    }

    public int getExperienceId() {
        return experienceId;
    }

    public void setExperienceId(int experienceId) {
        this.experienceId = experienceId;
    }

    public String getExperienceName() {
        return experienceName;
    }

    public void setExperienceName(String experienceName) {
        this.experienceName = experienceName;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public void setPriceMultiplier(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    @Override
    public String toString() {
        return experienceName;
    }
}
