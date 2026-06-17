package com.example.signsystem.ui.student;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.signsystem.R;
import com.example.signsystem.model.BaseResponse;
import com.example.signsystem.model.StudentSignRequest;
import com.example.signsystem.service.ApiService;
import com.example.signsystem.service.RetrofitClient;
import com.example.signsystem.utils.SPUtil;
import com.example.signsystem.utils.ToastUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentActivity extends AppCompatActivity {
    private EditText etSignCode;
    private Button btnSign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        initView();

        // 签到按钮点击事件
        btnSign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String signCode = etSignCode.getText().toString().trim();
                if (signCode.isEmpty()) {
                    ToastUtil.showShort(StudentActivity.this, "签到码不能为空");
                    return;
                }

                studentSign(signCode);
            }
        });
    }

    private void initView() {
        etSignCode = findViewById(R.id.et_sign_code);
        btnSign = findViewById(R.id.btn_sign);
    }

    private void studentSign(String signCode) {
        long userId = SPUtil.getLong("userId", 0);
        String token = SPUtil.getString("token", "");
        if (userId == 0 || token.isEmpty()) {
            ToastUtil.showShort(this, "请重新登录");
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        Call<BaseResponse> call = apiService.studentSign(
                userId,
                "Bearer " + token,
                new StudentSignRequest(signCode)
        );

        call.enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ToastUtil.showShort(StudentActivity.this, response.body().getMessage());
                } else {
                    ToastUtil.showShort(StudentActivity.this, "签到失败");
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                ToastUtil.showShort(StudentActivity.this, "网络错误：" + t.getMessage());
            }
        });
    }
}