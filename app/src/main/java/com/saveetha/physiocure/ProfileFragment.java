package com.saveetha.physiocure;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.model.ProfileResponse;
import com.saveetha.physiocure.model.UserModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    TextView fullNameText, membershipStatus, profileFullName, profileDob, profileGender, profileHeight,
            profileWeight, profileEmail, profilePhone, profileAddress, profileBlood,
            profileAllergy, profileEmergency;

    Button editBtn, logoutBtn;
    UserModel currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views
        fullNameText = view.findViewById(R.id.fullNameText);
        membershipStatus = view.findViewById(R.id.membershipStatus);
        profileFullName = view.findViewById(R.id.profileFullName);
        profileDob = view.findViewById(R.id.profileDob);
        profileGender = view.findViewById(R.id.profileGender);
        profileHeight = view.findViewById(R.id.profileHeight);
        profileWeight = view.findViewById(R.id.profileWeight);
        profileEmail = view.findViewById(R.id.profileEmail);
        profilePhone = view.findViewById(R.id.profilePhone);
        profileAddress = view.findViewById(R.id.profileAddress);
        profileBlood = view.findViewById(R.id.profileBlood);
        profileAllergy = view.findViewById(R.id.profileAllergy);
        profileEmergency = view.findViewById(R.id.profileEmergency);
        editBtn = view.findViewById(R.id.btnEdit);
        logoutBtn = view.findViewById(R.id.btnLogout);

        // Load profile
        int userId = getUserId();
        if (userId != -1) {
            loadUserProfile(userId);
        } else {
            Toast.makeText(getContext(), "User ID not found", Toast.LENGTH_SHORT).show();
        }

        editBtn.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(getContext(), EditProfileActivity.class);
                intent.putExtra("id", currentUser.getId());
                intent.putExtra("full_name", currentUser.getFullName());
                intent.putExtra("dob", currentUser.getDob());
                intent.putExtra("gender", currentUser.getGender());
                intent.putExtra("height", currentUser.getHeight());
                intent.putExtra("weight", currentUser.getWeight());
                intent.putExtra("email", currentUser.getEmail());
                intent.putExtra("mobile", currentUser.getMobile());
                intent.putExtra("address", currentUser.getAddress());
                intent.putExtra("blood_type", currentUser.getBlood_type());
                intent.putExtra("allergies", currentUser.getAllergies());
                intent.putExtra("emergency_contact", currentUser.getEmergency_contact());
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "Profile data not loaded", Toast.LENGTH_SHORT).show();
            }
        });

        logoutBtn.setOnClickListener(v -> showLogoutDialog());

        return view;
    }

    private void showLogoutDialog() {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    clearPreferences();
                    Intent intent = new Intent(getContext(), AuthActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void clearPreferences() {
        if (getContext() != null) {
            SharedPreferences prefs = requireContext().getSharedPreferences("PhysiocurePrefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
        }
    }

    private int getUserId() {
        if (getContext() == null) return -1;
        SharedPreferences prefs = requireContext().getSharedPreferences("PhysiocurePrefs", Context.MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    private void setTextOrHide(TextView textView, String value) {
        if (textView == null) return;
        if (TextUtils.isEmpty(value)) {
            textView.setText("N/A");
        } else {
            textView.setText(value);
        }
    }

    private void loadUserProfile(int userId) {
        if (!isAdded()) return;
        ApiClient.getApiService().getProfile(userId).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProfileResponse> call, @NonNull Response<ProfileResponse> response) {
                if (!isAdded()) return; // Avoid crash if fragment is detached

                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profileResponse = response.body();
                    if (profileResponse.getUser() != null) {
                        currentUser = profileResponse.getUser();

                        setTextOrHide(fullNameText, currentUser.getFullName());
                        setTextOrHide(profileFullName, currentUser.getFullName());
                        setTextOrHide(profileDob, currentUser.getDob());
                        setTextOrHide(profileGender, currentUser.getGender());
                        setTextOrHide(profileHeight, currentUser.getHeight());
                        setTextOrHide(profileWeight, currentUser.getWeight());
                        setTextOrHide(profileEmail, currentUser.getEmail());
                        setTextOrHide(profilePhone, currentUser.getMobile());
                        setTextOrHide(profileAddress, currentUser.getAddress());
                        setTextOrHide(profileBlood, currentUser.getBlood_type());
                        setTextOrHide(profileAllergy, currentUser.getAllergies());
                        setTextOrHide(profileEmergency, currentUser.getEmergency_contact());

                        membershipStatus.setText("Premium Member");
                    } else {
                        Toast.makeText(getContext(), "No user data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        int userId = getUserId();
        if (userId != -1) {
            loadUserProfile(userId);
        }
    }
}
