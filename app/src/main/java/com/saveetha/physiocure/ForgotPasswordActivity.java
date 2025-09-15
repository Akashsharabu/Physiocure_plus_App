package com.saveetha.physiocure;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.gson.JsonObject;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.BasicResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etOtp, etNewPassword;
    private Button btnSendOtp, btnVerifyOtp, btnResendOtp, btnResetPassword;

    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        btnResendOtp = findViewById(R.id.btnResendOtp);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        // Initial visibility setup
        etOtp.setVisibility(View.GONE);
        etNewPassword.setVisibility(View.GONE);
        btnVerifyOtp.setVisibility(View.GONE);
        btnResendOtp.setVisibility(View.GONE);
        btnResetPassword.setVisibility(View.GONE);

        // Step 1: Send OTP
        btnSendOtp.setOnClickListener(v -> {
            userEmail = etEmail.getText().toString().trim();
            if (TextUtils.isEmpty(userEmail)) {
                etEmail.setError("Enter email");
                return;
            }
            sendOtp(userEmail);
        });

        // Step 2: Verify OTP
        btnVerifyOtp.setOnClickListener(v -> {
            String otp = etOtp.getText().toString().trim();
            if (TextUtils.isEmpty(userEmail) || TextUtils.isEmpty(otp)) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            verifyOtp(userEmail, otp);
        });

        // Resend OTP
        btnResendOtp.setOnClickListener(v -> {
            if (TextUtils.isEmpty(userEmail)) {
                Toast.makeText(this, "Enter email first", Toast.LENGTH_SHORT).show();
                return;
            }
            sendOtp(userEmail);
        });

        // Step 3: Reset Password
        btnResetPassword.setOnClickListener(v -> {
            String newPassword = etNewPassword.getText().toString().trim();
            if (TextUtils.isEmpty(userEmail) || TextUtils.isEmpty(newPassword)) {
                Toast.makeText(this, "Enter new password", Toast.LENGTH_SHORT).show();
                return;
            }
            resetPassword(userEmail, newPassword);
        });
    }

    private void sendOtp(String email) {
        JsonObject json = new JsonObject();
        json.addProperty("email", email);

        ApiService api = ApiClient.getApiService();
        api.forgotPassword(json).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ForgotPasswordActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    if (response.body().isStatus()) {
                        // Update UI for OTP sent state
                        etEmail.setEnabled(false);
                        btnSendOtp.setVisibility(View.GONE);
                        etOtp.setVisibility(View.VISIBLE);
                        btnVerifyOtp.setVisibility(View.VISIBLE);
                        btnResendOtp.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Failed to send OTP", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(ForgotPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verifyOtp(String email, String otp) {
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("otp", otp);

        ApiService api = ApiClient.getApiService();
        api.verifyOtp(json).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BasicResponse res = response.body();
                    Toast.makeText(ForgotPasswordActivity.this, res.getMessage(), Toast.LENGTH_SHORT).show();
                    if (res.isStatus()) {
                        // Update UI for OTP verified state
                        etOtp.setEnabled(false);
                        btnVerifyOtp.setVisibility(View.GONE);
                        btnResendOtp.setVisibility(View.GONE);
                        etNewPassword.setVisibility(View.VISIBLE);
                        btnResetPassword.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Failed to verify OTP", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(ForgotPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetPassword(String email, String newPassword) {
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("new_password", newPassword);

        ApiService api = ApiClient.getApiService();
        api.resetPassword(json).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BasicResponse res = response.body();
                    Toast.makeText(ForgotPasswordActivity.this, res.getMessage(), Toast.LENGTH_SHORT).show();
                    if (res.isStatus()) {
                        finish(); // Go back to login
                    }
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Failed to reset password", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(ForgotPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
