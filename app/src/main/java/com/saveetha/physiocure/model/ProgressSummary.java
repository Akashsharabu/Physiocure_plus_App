package com.saveetha.physiocure.model;

import com.google.gson.annotations.SerializedName;

public class ProgressSummary {
    @SerializedName("weekly_completion")
    private Integer weeklyCompletion;

    @SerializedName("sessions_completed")
    private int sessionsCompleted;

    @SerializedName("exercises_done")
    private int exercisesDone;

    @SerializedName("total_hours")
    private double totalHours;

    @SerializedName("consistency")
    private double consistency;

    public Integer getWeeklyCompletion() { return weeklyCompletion; }
    public int getSessionsCompleted() { return sessionsCompleted; }
    public int getExercisesDone() { return exercisesDone; }
    public double getTotalHours() { return totalHours; }
    public double getConsistency() { return consistency; }
}
