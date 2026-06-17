package com.example.signsystem.ui.teacher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.StudentAttendanceResponse;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.utils.SPUtil;
import com.example.signsystem.utils.ToastUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentAttendanceActivity extends AppCompatActivity {
    private EditText etStudentId, etCourseId;
    private Button btnQuery;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);

        initView();

        // 处理从上一个Activity传递过来的课程ID
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("courseId")) {
            String courseId = intent.getStringExtra("courseId");
            etCourseId.setText(courseId);
        }

        btnQuery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                queryStudentAttendance();
            }
        });
    }

    private void initView() {
        etStudentId = findViewById(R.id.et_student_id);
        etCourseId = findViewById(R.id.et_course_id);
        btnQuery = findViewById(R.id.btn_query);
        tvResult = findViewById(R.id.tv_result);
    }

    private void queryStudentAttendance() {
        String studentIdStr = etStudentId.getText().toString().trim();
        String courseIdStr = etCourseId.getText().toString().trim();

        if (studentIdStr.isEmpty() || courseIdStr.isEmpty()) {
            ToastUtil.showShort(this, "请输入学生ID和课程ID");
            return;
        }

        try {
            long studentId = Long.parseLong(studentIdStr);
            long courseId = Long.parseLong(courseIdStr);

            // 获取用户ID和token
            long userId = SPUtil.getLong("userId", 0);
            String token = SPUtil.getString("token", "");
            if (userId == 0 || token.isEmpty()) {
                ToastUtil.showShort(this, "请重新登录");
                return;
            }

            // 调用API查询学生签到率
            ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
            Call<StudentAttendanceResponse> call = apiService.getStudentAttendance(
                    userId,
                    "Bearer " + token,
                    studentId,
                    courseId
            );

            call.enqueue(new Callback<StudentAttendanceResponse>() {
                @Override
                public void onResponse(Call<StudentAttendanceResponse> call, Response<StudentAttendanceResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        StudentAttendanceResponse attendanceResponse = response.body();
                        String result = "签到次数: " + attendanceResponse.getSignedCount() + "\n" +
                                "签到率: " + String.format("%.2f%%", attendanceResponse.getAttendanceRate());
                        tvResult.setText(result);
                    } else {
                        ToastUtil.showShort(StudentAttendanceActivity.this, "未找到签到数据");
                    }
                }

                @Override
                public void onFailure(Call<StudentAttendanceResponse> call, Throwable t) {
                    String errorMsg = t.getMessage() != null ? t.getMessage() : "网络请求失败";
                    ToastUtil.showShort(StudentAttendanceActivity.this, "网络错误：" + errorMsg);
                }
            });

        } catch (NumberFormatException e) {
            ToastUtil.showShort(this, "ID格式错误");
        }
    }
}