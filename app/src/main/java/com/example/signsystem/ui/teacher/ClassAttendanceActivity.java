package com.example.signsystem.ui.teacher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.ClassAttendanceItem;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.utils.SPUtil;
import com.example.signsystem.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClassAttendanceActivity extends AppCompatActivity {
    private EditText etCourseId;
    private Button btnQuery;
    private ListView lvAttendanceList;
    private List<ClassAttendanceItem> attendanceList = new ArrayList<>();
    private AttendanceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_attendance);

        initView();

        adapter = new AttendanceAdapter();
        lvAttendanceList.setAdapter(adapter);

        // 处理从上一个Activity传递过来的课程ID
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("courseId")) {
            String courseId = intent.getStringExtra("courseId");
            etCourseId.setText(courseId);
        }

        btnQuery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                queryClassAttendance();
            }
        });
    }

    private void initView() {
        etCourseId = findViewById(R.id.et_course_id);
        btnQuery = findViewById(R.id.btn_query);
        lvAttendanceList = findViewById(R.id.lv_attendance_list);
    }

    private void queryClassAttendance() {
        String courseIdStr = etCourseId.getText().toString().trim();

        if (courseIdStr.isEmpty()) {
            ToastUtil.showShort(this, "请输入课程ID");
            return;
        }

        try {
            long courseId = Long.parseLong(courseIdStr);

            // 获取用户ID和token
            long userId = SPUtil.getLong("userId", 0);
            String token = SPUtil.getString("token", "");
            if (userId == 0 || token.isEmpty()) {
                ToastUtil.showShort(this, "请重新登录");
                return;
            }

            // 调用API查询课堂签到情况
            ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
            Call<ClassAttendanceItem[]> call = apiService.getClassAttendance(
                    userId,
                    "Bearer " + token,
                    courseId
            );

            call.enqueue(new Callback<ClassAttendanceItem[]>() {
                @Override
                public void onResponse(Call<ClassAttendanceItem[]> call, Response<ClassAttendanceItem[]> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ClassAttendanceItem[] items = response.body();
                        if (items != null && items.length > 0) {
                            attendanceList.clear();
                            for (ClassAttendanceItem item : items) {
                                attendanceList.add(item);
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            attendanceList.clear();
                            adapter.notifyDataSetChanged();
                            ToastUtil.showShort(ClassAttendanceActivity.this, "未找到签到数据");
                        }
                    } else {
                        ToastUtil.showShort(ClassAttendanceActivity.this, "查询失败");
                    }
                }

                @Override
                public void onFailure(Call<ClassAttendanceItem[]> call, Throwable t) {
                    String errorMsg = t.getMessage() != null ? t.getMessage() : "网络请求失败";
                    ToastUtil.showShort(ClassAttendanceActivity.this, "网络错误：" + errorMsg);
                }
            });

        } catch (NumberFormatException e) {
            ToastUtil.showShort(this, "课程ID格式错误");
        }
    }

    // ListView的适配器
    private class AttendanceAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return attendanceList.size();
        }

        @Override
        public Object getItem(int position) {
            return attendanceList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = View.inflate(ClassAttendanceActivity.this, R.layout.item_attendance, null);
                holder = new ViewHolder();
                holder.tvCreateTime = convertView.findViewById(R.id.tv_create_time);
                holder.tvSignedCount = convertView.findViewById(R.id.tv_signed_count);
                holder.tvAttendanceRate = convertView.findViewById(R.id.tv_attendance_rate);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            ClassAttendanceItem item = attendanceList.get(position);
            holder.tvCreateTime.setText("创建时间: " + item.getCreateTime());
            holder.tvSignedCount.setText("签到人数: " + item.getSignedCount());
            holder.tvAttendanceRate.setText("签到率: " + String.format("%.2f%%", item.getAttendanceRate()));

            return convertView;
        }

        class ViewHolder {
            TextView tvCreateTime;
            TextView tvSignedCount;
            TextView tvAttendanceRate;
        }
    }
}