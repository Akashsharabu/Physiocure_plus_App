package com.saveetha.physiocure;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DayCompleteActivity extends AppCompatActivity {
    private int dayIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_complete);

        dayIndex = getIntent().getIntExtra("dayIndex", 1);

        TextView title = findViewById(R.id.dayCompleteTitle);
        TextView nextInfo = findViewById(R.id.nextExercise);

        title.setText("Day " + dayIndex + " Complete!");
        nextInfo.setText("Up Next: Day " + (dayIndex + 1));

        findViewById(R.id.continueButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("dayCompleted", dayIndex);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.laterButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("dayCompleted", dayIndex);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
