package com.trs.model;

import java.sql.Timestamp;

public class Policy {
    private int policyId;
    private String policyType;
    private String policyText;
    private Timestamp lastUpdated;

    public Policy() {
    }

    public Policy(int policyId, String policyType, String policyText, Timestamp lastUpdated) {
        this.policyId = policyId;
        this.policyType = policyType;
        this.policyText = policyText;
        this.lastUpdated = lastUpdated;
    }

    public int getPolicyId() {
        return policyId;
    }

    public void setPolicyId(int policyId) {
        this.policyId = policyId;
    }

    public String getPolicyType() {
        return policyType;
    }

    public void setPolicyType(String policyType) {
        this.policyType = policyType;
    }

    public String getPolicyText() {
        return policyText;
    }

    public void setPolicyText(String policyText) {
        this.policyText = policyText;
    }

    public Timestamp getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
