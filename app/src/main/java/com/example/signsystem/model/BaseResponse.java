package com.example.signsystem.model;

public class BaseResponse<T> {
    private String message;
    private T user; // 泛型字段：存储用户信息
    private String token;
    private T signTask;
    private T studentSign;

    // getUser()返回泛型T
    public T getUser() { return user; }
    public void setUser(T user) { this.user = user; }

    // 其他getter/setter保持不变
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public T getSignTask() { return signTask; }
    public void setSignTask(T signTask) { this.signTask = signTask; }
    public T getStudentSign() { return studentSign; }
    public void setStudentSign(T studentSign) { this.studentSign = studentSign; }
}