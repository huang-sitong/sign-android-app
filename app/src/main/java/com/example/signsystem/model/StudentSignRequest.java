package com.example.signsystem.model;

public class StudentSignRequest {
    private String signCode;

    public StudentSignRequest(String signCode) {
        this.signCode = signCode;
    }

    public String getSignCode() { return signCode; }
    public void setSignCode(String signCode) { this.signCode = signCode; }
}