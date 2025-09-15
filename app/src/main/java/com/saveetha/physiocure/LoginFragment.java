package com.saveetha.physiocure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.JsonObject;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginFragment extends Fragment {

    private EditText editTextMobileOrEmail, editTextPassword;
    private TextView tvForgotPassword;
    private Button buttonLogin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        editTextMobileOrEmail = view.findViewById(R.id.etMobile);
        editTextPassword = view.findViewById(R.id.etPassword);
        buttonLogin = view.findViewById(R.id.btnLogin);
        tvForgotPassword = view.findViewById(R.id.tvForgotPassword);

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), ForgotPasswordActivity.class));
        });

        buttonLogin.setOnClickListener(v -> {
            String input = editTextMobileOrEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (input.isEmpty()) {
                editTextMobileOrEmail.setError("Enter mobile or email");
                return;
            }
            if (password.isEmpty()) {
                editTextPassword.setError("Enter password");
                return;
            }

            doLogin(input, password);
        });

        return view;
    }

    private void doLogin(String identifier, String password) {
        JsonObject json = new JsonObject();
        json.addProperty("identifier", identifier);
        json.addProperty("password", password);

        ApiService apiService = ApiClient.getApiService();
        apiService.login(json).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.isStatus()) {
                        // Save user data in SharedPreferences
                        SharedPreferences prefs = requireContext().getSharedPreferences("PhysiocurePrefs", getContext().MODE_PRIVATE);
                        prefs.edit()
                                .putInt("user_id", loginResponse.getUser().getId())
                                .putString("name", loginResponse.getUser().getFullName())
                                .putString("email", loginResponse.getUser().getEmail())
                                .putString("mobile", loginResponse.getUser().getMobile())
                                .putBoolean("isLoggedIn", true)
                                .apply();

                        // Check category selection
                        String selectedCategory = prefs.getString("selected_category", null);
                        if (selectedCategory != null && !selectedCategory.isEmpty()) {
                            startActivity(new Intent(getContext(), MainActivity.class));
                        } else {
                            startActivity(new Intent(getContext(), ActivityInjurySelection.class));
                        }
                        requireActivity().finish();
                    } else {
                        Toast.makeText(getContext(), loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Server error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
