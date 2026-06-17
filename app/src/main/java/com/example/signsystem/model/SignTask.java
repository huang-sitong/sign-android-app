package com.example.signsystem.model;

public class SignTask {
    private long id;
    private String signCode; // 签到码
    private Course course; // 关联的课程
    private String startTime; // 签到开始时间（LocalDateTime格式）
    private String endTime; // 签到结束时间（LocalDateTime格式）
    private String status; // 状态：ACTIVE(进行中)、FINISHED(已结束)

    // Getter和Setter
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSignCode() {
        return signCode;
    }

    public void setSignCode(String signCode) {
        this.signCode = signCode;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}