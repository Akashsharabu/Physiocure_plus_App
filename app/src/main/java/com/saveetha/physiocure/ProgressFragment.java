package com.saveetha.physiocure;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.ChartData;
import com.saveetha.physiocure.model.ProgressResponse;
import com.saveetha.physiocure.model.ProgressSummary;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgressFragment extends Fragment {

    private TextView tvWeeklyPercent, tvWeeklyMessage;
    private ProgressBar progressBarWeekly;
    private BarChart barChart;

    // Stats
    private TextView tvSessions, tvExercises, tvHours, tvConsistency;
    private TextView tvSessionsT, tvExercisesT, tvHoursT, tvConsistencyT;

    @SuppressLint("CutPasteId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        // Weekly completion
        tvWeeklyPercent = view.findViewById(R.id.tvWeeklyPercent);
        tvWeeklyMessage = view.findViewById(R.id.tvWeeklyMessage);
        progressBarWeekly = view.findViewById(R.id.progressBarWeekly);

        // Stats (inside progress_stat_card includes)
        tvSessions = view.findViewById(R.id.sessionStat).findViewById(R.id.tvStatValue);
        tvExercises = view.findViewById(R.id.exerciseStat).findViewById(R.id.tvStatValue);
        tvHours = view.findViewById(R.id.hourStat).findViewById(R.id.tvStatValue);
        tvConsistency = view.findViewById(R.id.consistencyStat).findViewById(R.id.tvStatValue);

        tvSessionsT = view.findViewById(R.id.sessionStat).findViewById(R.id.tvStatTitle);
        tvExercisesT = view.findViewById(R.id.exerciseStat).findViewById(R.id.tvStatTitle);
        tvHoursT = view.findViewById(R.id.hourStat).findViewById(R.id.tvStatTitle);
        tvConsistencyT = view.findViewById(R.id.consistencyStat).findViewById(R.id.tvStatTitle);

        tvSessionsT.setText("Sessions");
        tvExercisesT.setText("Exercises");
        tvHoursT.setText("Hours");
        tvConsistencyT.setText("Consistency");

        // Chart
        barChart = view.findViewById(R.id.barChart);

        fetchProgressData();

        return view;
    }

    private int getUserId() {
        SharedPreferences prefs = requireContext().getSharedPreferences("PhysiocurePrefs", Context.MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    private void fetchProgressData() {
        if (!isAdded()) return;
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.getProgressSummary(getUserId()).enqueue(new Callback<ProgressResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProgressResponse> call, @NonNull Response<ProgressResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    ProgressSummary summary = response.body().getSummary();

                    // Weekly progress safely
                    int weeklyCompletion = summary != null && summary.getWeeklyCompletion() != null
                            ? summary.getWeeklyCompletion() : 0;
                    tvWeeklyPercent.setText(weeklyCompletion + "%");
                    progressBarWeekly.setProgress(weeklyCompletion);

                    if (weeklyCompletion >= 80) {
                        tvWeeklyMessage.setText("You're doing great! Keep it up!");
                        tvWeeklyMessage.setTextColor(Color.parseColor("#3CB371")); // green
                    } else {
                        tvWeeklyMessage.setText("Keep pushing! You’re almost there.");
                        tvWeeklyMessage.setTextColor(Color.parseColor("#FF9800")); // orange
                    }

                    // Stats safely
                    tvSessions.setText(summary != null ? String.valueOf(summary.getSessionsCompleted()) : "0");
                    tvExercises.setText(summary != null ? String.valueOf(summary.getExercisesDone()) : "0");
                    tvHours.setText(summary != null ? (summary.getTotalHours() + " hrs") : "0 hrs");
                    tvConsistency.setText(summary != null ? (summary.getConsistency() + "%") : "0%");

                    // Chart
                    List<ChartData> chartData = response.body().getChart();
                    setupBarChart(chartData != null ? chartData : new ArrayList<ChartData>());

                } else {
                    Toast.makeText(getContext(), "No progress data available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProgressResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Failed to load progress", Toast.LENGTH_SHORT).show();
                Log.e("ProgressFragment", "API Error: " + t.getMessage());
            }
        });
    }

    private void setupBarChart(List<ChartData> chartData) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        if (chartData.isEmpty()) {
            // Initialize with 7 days default
            for (int i = 0; i < 7; i++) {
                entries.add(new BarEntry(i, 0));
            }
            labels.add("Mon");
            labels.add("Tue");
            labels.add("Wed");
            labels.add("Thu");
            labels.add("Fri");
            labels.add("Sat");
            labels.add("Sun");
        } else {
            for (int i = 0; i < chartData.size(); i++) {
                entries.add(new BarEntry(i, chartData.get(i).getCompleted()));
                labels.add(chartData.get(i).getDay());
            }
        }

        BarDataSet dataSet = new BarDataSet(entries, "Weekly Activity");
        dataSet.setColor(Color.parseColor("#2E88FF"));
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setGranularity(1f);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}
