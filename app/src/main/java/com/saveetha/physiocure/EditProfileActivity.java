package com.saveetha.physiocure;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;


import com.google.gson.JsonObject;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.BasicResponse;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etFullName, etDOB, etHeight, etWeight, etAddress, etAllergies, etEmergencyContact;
    private Spinner spinnerGender, spinnerBloodType;
    private Button btnUpdate;

    private int userId;

    String[] genderOptions = {"Male", "Female", "Other"};
    String[] bloodOptions = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();
        loadIntentData();
        setupSpinners();
        setupDatePicker();

        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etDOB = findViewById(R.id.etDOB);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etAddress = findViewById(R.id.etAddress);
        etAllergies = findViewById(R.id.etAllergies);
        etEmergencyContact = findViewById(R.id.etEmergencyContact);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerBloodType = findViewById(R.id.spinnerBloodType);
        btnUpdate = findViewById(R.id.btnUpdate);
    }

    private void setupSpinners() {
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genderOptions);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodOptions);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBloodType.setAdapter(bloodAdapter);
    }

    private void setupDatePicker() {
        etDOB.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int y = calendar.get(Calendar.YEAR);
            int m = calendar.get(Calendar.MONTH);
            int d = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                String dob = year + "-" + (month + 1) + "-" + dayOfMonth;
                etDOB.setText(dob);
            }, y, m, d);

            dpd.show();
        });
    }

    private void loadIntentData() {
        Intent intent = getIntent();
        userId = intent.getIntExtra("id", 0);
        etFullName.setText(intent.getStringExtra("full_name"));
        etDOB.setText(intent.getStringExtra("dob"));
        etHeight.setText(intent.getStringExtra("height"));
        etWeight.setText(intent.getStringExtra("weight"));
        etAddress.setText(intent.getStringExtra("address"));
        etAllergies.setText(intent.getStringExtra("allergies"));
        etEmergencyContact.setText(intent.getStringExtra("emergency_contact"));

        String gender = intent.getStringExtra("gender");
        String blood = intent.getStringExtra("blood_type");

        setSpinnerSelection(spinnerGender, genderOptions, gender);
        setSpinnerSelection(spinnerBloodType, bloodOptions, blood);
    }

    private void setSpinnerSelection(Spinner spinner, String[] options, String value) {
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void updateProfile() {
        int id = userId;
        String fullName = etFullName.getText().toString();
        String dob = etDOB.getText().toString();
        String gender = spinnerGender.getSelectedItem().toString();
        String height = etHeight.getText().toString();
        String weight = etWeight.getText().toString();
        String address = etAddress.getText().toString();
        String bloodType = spinnerBloodType.getSelectedItem().toString();
        String allergies = etAllergies.getText().toString();
        String emergencyContact = etEmergencyContact.getText().toString();

        // API Call (Using Retrofit)
        ApiService api = ApiClient.getClient().create(ApiService.class);

        JsonObject body = new JsonObject();
        body.addProperty("id", id);
        body.addProperty("full_name", fullName);
        body.addProperty("dob", dob);
        body.addProperty("gender", gender);
        body.addProperty("height", height);
        body.addProperty("weight", weight);
        body.addProperty("address", address);
        body.addProperty("blood_type", bloodType);
        body.addProperty("allergies", allergies);
        body.addProperty("emergency_contact", emergencyContact);

        Call<JsonObject> call = api.updateUserProfile(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EditProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
