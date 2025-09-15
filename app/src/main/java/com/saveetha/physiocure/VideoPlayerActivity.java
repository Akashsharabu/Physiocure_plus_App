package com.saveetha.physiocure;

import static androidx.media3.common.Player.STATE_READY;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.UpdateProgressRequest;
import com.saveetha.physiocure.model.UpdateProgressResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VideoPlayerActivity extends AppCompatActivity {

    private PlayerView playerView;
    private ExoPlayer player;
    private YouTubePlayerView youtubePlayerView;
    private Handler handler = new Handler();

    private int userId, videoId, dayIndex, totalSeconds;
    private String category, videoUrl;

    private Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            if (player != null && totalSeconds > 0) {
                int playedSeconds = (int) (player.getCurrentPosition() / 1000);
                boolean isCompleted = playedSeconds >= totalSeconds;

                sendProgressToServer(playedSeconds, isCompleted ? 1 : 0);

                handler.postDelayed(this, 5000);
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        playerView = findViewById(R.id.playerView);
        youtubePlayerView = findViewById(R.id.youtubePlayerView);

        // Get values from intent
        userId = getIntent().getIntExtra("user_id", 0);
        videoId = getIntent().getIntExtra("video_id", 0);
        dayIndex = getIntent().getIntExtra("dayIndex", 1);
        category = getIntent().getStringExtra("category");
        videoUrl = getIntent().getStringExtra("video_url");

        // Check if it's a YouTube URL
        if (videoUrl != null && (videoUrl.contains("youtube.com") || videoUrl.contains("youtu.be"))) {
            Toast.makeText(this, "Loading YouTube Player...", Toast.LENGTH_SHORT).show();
            initYouTubePlayer(videoUrl);
        } else {
            // Prepend base URL if videoUrl is not fully qualified
            if (videoUrl != null) {
                videoUrl = ApiClient.BASE_URL + videoUrl;
            }

            Toast.makeText(this, "Loading ExoPlayer...", Toast.LENGTH_SHORT).show();
            initExoPlayer(videoUrl);
        }
    }

    private void initExoPlayer(String url) {
        playerView.setVisibility(View.VISIBLE);
        youtubePlayerView.setVisibility(View.GONE);

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(url));
        player.setMediaItem(mediaItem);

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == STATE_READY) {
                    totalSeconds = (int) (player.getDuration() / 1000);
                    handler.postDelayed(updateRunnable, 5000);
                }

                if (state == Player.STATE_ENDED) {
                    redirectAfterCompletion();
                }
            }
        });

        player.prepare();
        player.play();
    }

    private void initYouTubePlayer(String url) {
        playerView.setVisibility(View.GONE);
        youtubePlayerView.setVisibility(View.VISIBLE);

        getLifecycle().addObserver(youtubePlayerView);

        String ytVideoId = extractYoutubeId(url);

        youtubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(YouTubePlayer youTubePlayer) {
                youTubePlayer.loadVideo(ytVideoId, 0);
            }

            @Override
            public void onVideoDuration(@NonNull YouTubePlayer youTubePlayer, float duration) {
                totalSeconds = (int) duration;
            }

            @Override
            public void onCurrentSecond(@NonNull YouTubePlayer youTubePlayer, float second) {
                int playedSeconds = (int) second;
                boolean isCompleted = playedSeconds >= totalSeconds;

                sendProgressToServer(playedSeconds, isCompleted ? 1 : 0);

                if (isCompleted) {
                    redirectAfterCompletion();
                }
            }
        });
    }

    private String extractYoutubeId(String url) {
        if (url.contains("v=")) {
            return Uri.parse(url).getQueryParameter("v");
        } else if (url.contains("youtu.be/")) {
            return url.substring(url.lastIndexOf("/") + 1);
        }
        return "";
    }

    private void sendProgressToServer(int playedSeconds, int isCompleted) {
        ApiService api = ApiClient.getApiService();
        UpdateProgressRequest req = new UpdateProgressRequest(
                userId, category, videoId, playedSeconds, totalSeconds, isCompleted
        );

        api.updateProgress(req).enqueue(new Callback<UpdateProgressResponse>() {
            @Override
            public void onResponse(Call<UpdateProgressResponse> call, Response<UpdateProgressResponse> response) {}

            @Override
            public void onFailure(Call<UpdateProgressResponse> call, Throwable t) {}
        });
    }

    private void redirectAfterCompletion() {
        if (dayIndex < 7) {
            Intent intent = new Intent(this, DayCompleteActivity.class);
            intent.putExtra("dayIndex", dayIndex);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, CongratulationsActivity.class);
            startActivity(intent);
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateRunnable);
        if (player != null) player.release();
        if (youtubePlayerView != null) youtubePlayerView.release();
    }
}
