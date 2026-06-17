package com.example.signsystem.ui.login;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.RegisterRequest;
import com.example.signsystem.model.User;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.utils.ToastUtil; // 修正包名：从utils改为util（与LoginActivity统一）

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername, etPassword, etRealName;
    private RadioGroup rgRole;
    private Button btnRegister;
    private String role = "STUDENT"; // 默认学生

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initView();

        // 角色选择
        rgRole.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb_teacher) {
                    role = "TEACHER";
                } else {
                    role = "STUDENT";
                }
            }
        });

        // 注册按钮点击事件
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String realName = etRealName.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty() || realName.isEmpty()) {
                    ToastUtil.showShort(RegisterActivity.this, "请完善注册信息");
                    return;
                }

                register(username, password, realName, role);
            }
        });
    }

    private void initView() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etRealName = findViewById(R.id.et_real_name);
        rgRole = findViewById(R.id.rg_role);
        btnRegister = findViewById(R.id.btn_register);
        ((RadioButton) findViewById(R.id.rb_student)).setChecked(true);
    }

    private void register(String username, String password, String realName, String role) {
        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);

        Call<BaseResponse<User>> call = apiService.register(new RegisterRequest(username, password, realName, role));

        call.enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<User> baseResponse = response.body();
                    // 处理message可能为null的情况
                    String message = baseResponse.getMessage() != null ? baseResponse.getMessage() : "注册成功";
                    ToastUtil.showShort(RegisterActivity.this, message);
                    finish(); // 注册成功返回登录页
                } else {
                    // 显示服务器返回的错误信息
                    String errorMsg = response.message() != null ? response.message() : "注册失败";
                    ToastUtil.showShort(RegisterActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                // 避免Throwable.getMessage()为null导致的异常
                String errorMsg = t.getMessage() != null ? t.getMessage() : "网络请求失败";
                ToastUtil.showShort(RegisterActivity.this, "网络错误：" + errorMsg);
            }
        });
    }
}