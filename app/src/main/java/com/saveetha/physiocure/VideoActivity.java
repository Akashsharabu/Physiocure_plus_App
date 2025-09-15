package com.saveetha.physiocure;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class VideoActivity extends AppCompatActivity {
    private VideoView videoView;
    private int dayIndex;
    private boolean isLastDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        dayIndex = getIntent().getIntExtra("dayIndex", 1);
        isLastDay = getIntent().getBooleanExtra("isLastDay", false);

        videoView = findViewById(R.id.videoView);
//        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.sample_video);
//        videoView.setVideoURI(videoUri);
        videoView.start();

        videoView.setOnCompletionListener(mp -> {
            Intent intent;
            if (isLastDay) {
                intent = new Intent(this, CongratulationsActivity.class);
            } else {
                intent = new Intent(this, DayCompleteActivity.class);
                intent.putExtra("dayIndex", dayIndex);
            }
            startActivity(intent);
            finish();
        });
    }
}
