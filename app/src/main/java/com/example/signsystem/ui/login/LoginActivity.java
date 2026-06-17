package com.example.signsystem.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.LoginRequest;
import com.example.signsystem.model.User;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.ui.student.StudentActivity;
import com.example.signsystem.ui.teacher.TeacherActivity;
import com.example.signsystem.utils.SPUtil; // 注意包名：若工具类在util包下，修正为util
import com.example.signsystem.utils.ToastUtil; // 同上

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        SPUtil.init(this);

        initView();

        // 登录按钮点击事件
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                if (username.isEmpty() || password.isEmpty()) {
                    ToastUtil.showShort(LoginActivity.this, "用户名或密码不能为空");
                    return;
                }

                login(username, password);
            }
        });

        // 跳转到注册
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void initView() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
    }

    private void login(String username, String password) {
        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        // 指定泛型为User
        Call<BaseResponse<User>> call = apiService.login(new LoginRequest(username, password));

        call.enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<User> baseResponse = response.body();
                    // 直接获取User对象
                    User user = baseResponse.getUser();
                    String token = baseResponse.getToken();

                    if (user == null || token == null || token.isEmpty()) {
                        ToastUtil.showShort(LoginActivity.this, "登录信息不完整");
                        return;
                    }

                    // 保存用户信息
                    SPUtil.putLong("userId", user.getId());
                    SPUtil.putString("token", token);
                    SPUtil.putString("role", user.getRole());

                    // 根据角色跳转
                    if ("TEACHER".equals(user.getRole())) {
                        startActivity(new Intent(LoginActivity.this, TeacherActivity.class));
                    } else if ("STUDENT".equals(user.getRole())) {
                        startActivity(new Intent(LoginActivity.this, StudentActivity.class));
                    } else {
                        ToastUtil.showShort(LoginActivity.this, "未知角色");
                        return;
                    }
                    finish();
                } else {
                    ToastUtil.showShort(LoginActivity.this, "登录失败：" + (response.message() != null ? response.message() : "服务器无响应"));
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                ToastUtil.showShort(LoginActivity.this, "网络错误：" + t.getMessage());
            }
        });
    }
}