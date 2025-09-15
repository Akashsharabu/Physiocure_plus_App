package com.saveetha.physiocure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityInjurySelection extends AppCompatActivity {

    LinearLayout neckLayout, backLayout, ShoulderLayout, handsLayout, legsLayout;
    String selectedCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_injury_selection);

        neckLayout = findViewById(R.id.neckLayout);
        backLayout = findViewById(R.id.backLayout);
        ShoulderLayout = findViewById(R.id.stomachLayout);
        handsLayout = findViewById(R.id.handsLayout);
        legsLayout = findViewById(R.id.legsLayout);

        setClickListener(neckLayout, "Neck");
        setClickListener(backLayout, "Back");
        setClickListener(ShoulderLayout, "Shoulder");
        setClickListener(handsLayout, "Hands");
        setClickListener(legsLayout, "Legs");

        findViewById(R.id.nextButton).setOnClickListener(v -> {
            if (selectedCategory == null) {
                Toast.makeText(ActivityInjurySelection.this, "Please select a category first", Toast.LENGTH_SHORT).show();
            } else {
                // Save category in SharedPreferences
                SharedPreferences prefs = getSharedPreferences("PhysiocurePrefs", MODE_PRIVATE);
                prefs.edit().putString("selected_category", selectedCategory).apply();

                Toast.makeText(ActivityInjurySelection.this, selectedCategory + " saved", Toast.LENGTH_SHORT).show();

                // Now go to MainActivity
                startActivity(new Intent(ActivityInjurySelection.this, MainActivity.class));
                finish();
            }
        });
    }

    private void setClickListener(LinearLayout layout, String bodyPart) {
        layout.setOnClickListener(v -> {
            selectedCategory = bodyPart;
            Toast.makeText(ActivityInjurySelection.this, bodyPart + " selected", Toast.LENGTH_SHORT).show();
        });
    }
}
