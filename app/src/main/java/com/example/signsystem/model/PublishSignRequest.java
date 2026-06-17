package com.example.signsystem.model;

public class PublishSignRequest {
    private long courseId;
    private String startTime;
    private String endTime;

    public PublishSignRequest(long courseId, String startTime, String endTime) {
        this.courseId = courseId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getter和Setter
    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}