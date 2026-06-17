package com.example.signsystem.service;

import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.ClassAttendanceItem;
import com.example.signsystem.model.LoginRequest;
import com.example.signsystem.model.PublishSignRequest;
import com.example.signsystem.model.RegisterRequest;
import com.example.signsystem.model.SignTask;
import com.example.signsystem.model.StudentAttendanceResponse;
import com.example.signsystem.model.StudentSignRequest;
import com.example.signsystem.model.User;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {
    // 注册接口：返回BaseResponse<User>
    @POST("auth/register")
    Call<BaseResponse<User>> register(@Body RegisterRequest request);

    // 登录接口：返回BaseResponse<User>（关键修改）
    @POST("auth/login")
    Call<BaseResponse<User>> login(@Body LoginRequest request);

    // 发布签到任务
    @POST("sign/publish")
    Call<BaseResponse<SignTask>> publishSign(
            @Header("userId") long userId,
            @Header("Authorization") String token,
            @Body PublishSignRequest request
    );

    // 学生签到
    @POST("sign/student")
    Call<BaseResponse> studentSign(
            @Header("userId") long userId,
            @Header("Authorization") String token,
            @Body StudentSignRequest request
    );

    // 查询学生签到率
    @GET("search/attendance/student")
    Call<StudentAttendanceResponse> getStudentAttendance(
            @Header("userId") long userId,
            @Header("Authorization") String token,
            @Query("studentId") long studentId,
            @Query("courseId") long courseId
    );

    // 查询课堂签到情况
    @GET("search/attendance/tasks")
    Call<ClassAttendanceItem[]> getClassAttendance(
            @Header("userId") long userId,
            @Header("Authorization") String token,
            @Query("courseId") long courseId
    );
}