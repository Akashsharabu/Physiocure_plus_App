package com.saveetha.physiocure.adapter;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.saveetha.physiocure.R;
import com.saveetha.physiocure.VideoPlayerActivity;
import com.saveetha.physiocure.model.VideoModel;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ViewHolder> {

    private List<VideoModel> exerciseList;
    private Context context;

    public ExerciseAdapter(Context context, List<VideoModel> exerciseList) {
        this.context = context;
        this.exerciseList = exerciseList;
    }

    @NonNull
    @Override
    public ExerciseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exercise, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseAdapter.ViewHolder holder, int position) {
        VideoModel video = exerciseList.get(position);

        // Title: Day + title
        holder.tvTitle.setText("Day " + video.getDay() + ": " + video.getTitle());

        // Duration (from API, in minutes)
        holder.tvDuration.setText(video.getDuration_minutes() + " mins");

        // Load thumbnail using Glide
        Glide.with(context)
                .load(video.getThumbnail_url())
                .placeholder(R.drawable.placeholder_neck) // fallback placeholder
                .into(holder.imgThumbnail);

        // Lock / Unlock / Play logic
        if (video.isIs_locked()) {
            holder.imgLock.setVisibility(View.VISIBLE);
            holder.imgPlay.setVisibility(View.GONE);
            holder.tvActionButton.setText("Locked");
        } else {
            holder.imgLock.setVisibility(View.GONE);
            holder.imgPlay.setVisibility(View.VISIBLE);

            if (video.getIs_completed() == 1) {
                holder.tvActionButton.setText("Completed");
            } else {
                holder.tvActionButton.setText("Start");

            }
            holder.tvActionButton.setOnClickListener(v -> {
                if (!video.isIs_locked()  ) {
                    Intent intent = new Intent(context, VideoPlayerActivity.class);
                    SharedPreferences pref = holder.itemView.getContext().getSharedPreferences("PhysiocurePrefs",MODE_PRIVATE);
                    int userId = pref.getInt("user_id",0);
                    intent.putExtra("user_id", userId);
                    intent.putExtra("video_id", video.getId());
                    intent.putExtra("category", "neck"); // or pass actual category
                    intent.putExtra("video_url", video.getVideo_url());
                    intent.putExtra("dayIndex", video.getDay());
                    intent.putExtra("total_seconds", video.getDuration_minutes() * 60);
                    context.startActivity(intent);
                }
            });
        }



    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDuration, tvActionButton;
        ImageView imgThumbnail, imgPlay, imgLock;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvActionButton = itemView.findViewById(R.id.tvActionButton);
            imgThumbnail = itemView.findViewById(R.id.imgThumbnail);
            imgPlay = itemView.findViewById(R.id.imgPlay);
            imgLock = itemView.findViewById(R.id.imgLock);
        }
    }
}
