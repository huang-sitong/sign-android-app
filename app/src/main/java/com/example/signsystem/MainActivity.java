package com.example.signsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.ui.login.LoginActivity;
import com.example.signsystem.ui.student.StudentActivity;
import com.example.signsystem.ui.teacher.TeacherActivity;
import com.example.signsystem.utils.SPUtil;

public class MainActivity extends AppCompatActivity {

    // 启动页停留时间（毫秒）
    private static final int SPLASH_DELAY = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 初始化SharedPreferences工具类
        SPUtil.init(this);

        // 延迟跳转，显示启动页
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkLoginStatus();
            }
        }, SPLASH_DELAY);
    }

    /**
     * 检查用户登录状态：
     * - 已登录（有userId、token、role）：直接跳转到对应角色界面
     * - 未登录：跳转登录界面
     */
    private void checkLoginStatus() {
        long userId = SPUtil.getLong("userId", 0);
        String token = SPUtil.getString("token", "");
        String role = SPUtil.getString("role", "");

        Intent intent;
        if (userId != 0 && !token.isEmpty() && !role.isEmpty()) {
            // 已登录：根据角色跳转
            if ("TEACHER".equals(role)) {
                intent = new Intent(this, TeacherActivity.class);
            } else if ("STUDENT".equals(role)) {
                intent = new Intent(this, StudentActivity.class);
            } else {
                // 角色异常，跳转登录页
                intent = new Intent(this, LoginActivity.class);
            }
        } else {
            // 未登录：跳转登录页
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // 关闭启动页，避免用户返回
    }
}