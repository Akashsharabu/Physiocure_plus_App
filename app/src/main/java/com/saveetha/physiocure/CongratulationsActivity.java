package com.saveetha.physiocure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.saveetha.physiocure.databinding.ActivityCongratulationsBinding;

public class CongratulationsActivity extends AppCompatActivity {

    ActivityCongratulationsBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding =  ActivityCongratulationsBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        binding.btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        SharedPreferences prefs =getSharedPreferences("PhysiocurePrefs",MODE_PRIVATE);
        String selectedCategory = prefs.getString("selected_category", null);
        binding.category.setText("You've successfully completed\\nyour 7-Day "+selectedCategory+" Strengthening Program!");

    }
}
