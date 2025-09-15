package com.saveetha.physiocure;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.saveetha.physiocure.adapter.CalendarAdapter;
import com.saveetha.physiocure.adapter.ExerciseAdapter;
import com.saveetha.physiocure.api.ApiClient;
import com.saveetha.physiocure.api.ApiService;
import com.saveetha.physiocure.model.CalendarDayModel;
import com.saveetha.physiocure.model.VideoModel;
import com.saveetha.physiocure.model.VideoResponse;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView, calendarRecycler;
    private TextView titleText;
    private ExerciseAdapter adapter;
    private final List<VideoModel> exerciseList = new ArrayList<>();
    private String selectedPart;
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        titleText = view.findViewById(R.id.textSelectedPart);
        recyclerView = view.findViewById(R.id.recyclerView);
        calendarRecycler = view.findViewById(R.id.calendarRecyclerView);

        SharedPreferences prefs = requireContext().getSharedPreferences("PhysiocurePrefs", getContext().MODE_PRIVATE);
        selectedPart = prefs.getString("selected_category", null);
        userId = prefs.getInt("user_id", 0);

        titleText.setText("Selected: " + selectedPart);

        adapter = new ExerciseAdapter(requireContext(), exerciseList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        fetchVideos(userId, selectedPart);

        return view;
    }

    private void fetchVideos(int userId, String category) {
        ApiService apiService = ApiClient.getApiService();
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", userId);
        body.put("category", category);

        apiService.getVideos(body).enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (!isAdded()) return; // Fragment detached, skip

                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    exerciseList.clear();
                    exerciseList.addAll(response.body().getVideos());
                    adapter.notifyDataSetChanged();

                    setupCalendar(exerciseList);
                } else {
                    if (isAdded()) {
                        String msg = (response.body() != null) ? response.body().getMessage() : "Unknown error";
                        Toast.makeText(requireContext(), "Failed: " + msg, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setupCalendar(List<VideoModel> videos) {
        List<CalendarDayModel> calendarDays = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd", Locale.getDefault());

        int earliestCompletedDay = Integer.MAX_VALUE;
        for (VideoModel video : videos) {
            if (video.getIs_completed() == 1 && video.getDay() < earliestCompletedDay) {
                earliestCompletedDay = video.getDay();
            }
        }

        Calendar calendar = Calendar.getInstance();
        if (earliestCompletedDay != Integer.MAX_VALUE) {
            calendar.add(Calendar.DAY_OF_MONTH, -(earliestCompletedDay - 1));
        }

        int totalDays = 7;
        for (int i = 0; i < totalDays; i++) {
            String day = dayFormat.format(calendar.getTime());
            String date = dateFormat.format(calendar.getTime());

            boolean isToday = (calendar.get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().get(Calendar.DAY_OF_YEAR));

            boolean isFinished = false;
            for (VideoModel video : videos) {
                if (video.getDay() == (i + 1) && video.getIs_completed() == 1) {
                    isFinished = true;
                    break;
                }
            }

            calendarDays.add(new CalendarDayModel(day, date, isFinished, isToday));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        calendarRecycler.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        calendarRecycler.setAdapter(new CalendarAdapter(requireContext(), calendarDays));
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchVideos(userId, selectedPart);
    }
}
