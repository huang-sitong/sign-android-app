package com.example.signsystem.ui.teacher;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.PublishSignRequest;
import com.example.signsystem.model.SignTask;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.utils.SPUtil;
import com.example.signsystem.utils.ToastUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherActivity extends AppCompatActivity {
    private EditText etCourseId, etStartTime, etEndTime;
    private Button btnPublish, btnQueryStudentAttendance, btnQueryClassAttendance, btnStartDate, btnEndDate;
    private TextView tvSignCode;
    private String selectedStartDate = "";
    private String selectedEndDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        initView();

        // 发布签到按钮点击事件
        btnPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String courseIdStr = etCourseId.getText().toString().trim();
                String startTimeStr = etStartTime.getText().toString().trim();
                String endTimeStr = etEndTime.getText().toString().trim();

                if (courseIdStr.isEmpty() || selectedStartDate.isEmpty() || selectedEndDate.isEmpty()) {
                    ToastUtil.showShort(TeacherActivity.this, "请完善课程ID和选择日期");
                    return;
                }

                long courseId;
                try {
                    courseId = Long.parseLong(courseIdStr);
                } catch (NumberFormatException e) {
                    ToastUtil.showShort(TeacherActivity.this, "课程ID格式错误");
                    return;
                }

                // 组合日期和时间
                String startTime = combineDateTime(selectedStartDate, startTimeStr);
                String endTime = combineDateTime(selectedEndDate, endTimeStr);

                publishSign(courseId, startTime, endTime);
            }
        });

        // 查询学生签到率按钮点击事件
        btnQueryStudentAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, StudentAttendanceActivity.class);
                // 如果已经输入了课程ID，可以传递给下一个Activity
                String courseIdStr = etCourseId.getText().toString().trim();
                if (!courseIdStr.isEmpty()) {
                    intent.putExtra("courseId", courseIdStr);
                }
                startActivity(intent);
            }
        });

        // 查询课堂签到情况按钮点击事件
        btnQueryClassAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, ClassAttendanceActivity.class);
                // 如果已经输入了课程ID，可以传递给下一个Activity
                String courseIdStr = etCourseId.getText().toString().trim();
                if (!courseIdStr.isEmpty()) {
                    intent.putExtra("courseId", courseIdStr);
                }
                startActivity(intent);
            }
        });
    }

    private void initView() {
        etCourseId = findViewById(R.id.et_course_id);
        etStartTime = findViewById(R.id.et_start_time);
        etEndTime = findViewById(R.id.et_end_time);
        btnPublish = findViewById(R.id.btn_publish);
        tvSignCode = findViewById(R.id.tv_sign_code);
        btnQueryStudentAttendance = findViewById(R.id.btn_query_student_attendance);
        btnQueryClassAttendance = findViewById(R.id.btn_query_class_attendance);
        btnStartDate = findViewById(R.id.btn_start_date);
        btnEndDate = findViewById(R.id.btn_end_date);
        
        // 设置日期选择按钮点击事件
        btnStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(true);
            }
        });
        
        btnEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(false);
            }
        });
    }
    
    /**
     * 显示日期选择对话框
     * @param isStartDate 是否为开始日期
     */
    private void showDatePickerDialog(final boolean isStartDate) {
        // 获取当前日期
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int year = calendar.get(java.util.Calendar.YEAR);
        int month = calendar.get(java.util.Calendar.MONTH);
        int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);
        
        // 创建日期选择对话框
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        // 月份从0开始，所以需要加1
                        String monthStr = (month + 1) < 10 ? "0" + (month + 1) : String.valueOf(month + 1);
                        String dayStr = dayOfMonth < 10 ? "0" + dayOfMonth : String.valueOf(dayOfMonth);
                        String date = year + "-" + monthStr + "-" + dayStr;
                        
                        if (isStartDate) {
                            selectedStartDate = date;
                            btnStartDate.setText("开始日期: " + date);
                        } else {
                            selectedEndDate = date;
                            btnEndDate.setText("结束日期: " + date);
                        }
                    }
                },
                year, month, day
        );
        
        // 显示对话框
        datePickerDialog.show();
    }
    
    /**
     * 组合日期和时间成API要求的格式
     * @param date 日期字符串(yyyy-MM-dd)
     * @param time 时间字符串(HH:mm)
     * @return 格式化后的时间字符串(yyyy-MM-dd'T'HH:mm:ss)
     */
    private String combineDateTime(String date, String time) {
        if (time.isEmpty() || time.length() < 5) {
            // 如果时间为空或格式不正确，默认设置为00:00:00
            return date + "T00:00:00";
        }
        return date + "T" + time + ":00";
    }

    private void publishSign(long courseId, String startTime, String endTime) {
        long userId = SPUtil.getLong("userId", 0);
        String token = SPUtil.getString("token", "");
        if (userId == 0 || token.isEmpty()) {
            ToastUtil.showShort(this, "请重新登录");
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        Call<BaseResponse<SignTask>> call = apiService.publishSign(
                userId,
                "Bearer " + token,
                new PublishSignRequest(courseId, startTime, endTime)
        );

        call.enqueue(new Callback<BaseResponse<SignTask>>() {
            @Override
            public void onResponse(Call<BaseResponse<SignTask>> call, Response<BaseResponse<SignTask>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ToastUtil.showShort(TeacherActivity.this, response.body().getMessage());
                    
                    // 获取签到任务信息并显示签到码
                    SignTask signTask = response.body().getSignTask();
                    if (signTask != null && signTask.getSignCode() != null) {
                        tvSignCode.setText("签到码: " + signTask.getSignCode());
                        tvSignCode.setVisibility(View.VISIBLE);
                    } else {
                        ToastUtil.showShort(TeacherActivity.this, "未获取到签到码");
                    }
                } else {
                    ToastUtil.showShort(TeacherActivity.this, "发布失败");
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<SignTask>> call, Throwable t) {
                // 避免Throwable.getMessage()为null导致的异常
                String errorMsg = t.getMessage() != null ? t.getMessage() : "网络请求失败";
                ToastUtil.showShort(TeacherActivity.this, "网络错误：" + errorMsg);
            }
        });
    }
}