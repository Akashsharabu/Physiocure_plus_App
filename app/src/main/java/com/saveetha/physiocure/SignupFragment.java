package com.saveetha.physiocure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.JsonObject;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.BasicResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupFragment extends Fragment {

    private EditText editTextName, editTextMobile, editTextEmail, editTextPassword;
    private Button buttonSignup;

    public SignupFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        editTextName = view.findViewById(R.id.etName);
        editTextMobile = view.findViewById(R.id.etMobile);
        editTextEmail = view.findViewById(R.id.etEmail);
        editTextPassword = view.findViewById(R.id.etPassword);
        buttonSignup = view.findViewById(R.id.btnSignup);

        buttonSignup.setOnClickListener(v -> {
            String name = editTextName.getText().toString().trim();
            String mobile = editTextMobile.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                editTextName.setError("Enter name");
                return;
            }
            if (TextUtils.isEmpty(mobile)) {
                editTextMobile.setError("Enter mobile");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                editTextEmail.setError("Enter email");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                editTextPassword.setError("Enter password");
                return;
            }

            doSignup(name, mobile, email, password);
        });

        return view;
    }

    private void doSignup(String name, String mobile, String email, String password) {
        if (!isAdded()) return;
        JsonObject json = new JsonObject();
        json.addProperty("full_name", name);
        json.addProperty("mobile", mobile);
        json.addProperty("email", email);
        json.addProperty("password", password);

        ApiService apiService = ApiClient.getApiService();
        apiService.signup(json).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BasicResponse res = response.body();
                    Toast.makeText(getContext(), res.getMessage(), Toast.LENGTH_SHORT).show();
                    if (res.isStatus()) {
                        if (getActivity() instanceof AuthActivity) {
                            ((AuthActivity) getActivity()).runOnUiThread(() -> {
                                TabLayout tabLayout = getActivity().findViewById(R.id.tabLayout);
                                if (tabLayout != null) {
                                    tabLayout.getTabAt(0).select(); // Select the Login tab
                                }
                            });
                        }
                    }
                } else {
                    Toast.makeText(getContext(), "Signup failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
