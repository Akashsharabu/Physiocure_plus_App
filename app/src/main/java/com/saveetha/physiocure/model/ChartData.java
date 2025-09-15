package com.saveetha.physiocure.model;

import com.google.gson.annotations.SerializedName;

public class ChartData {
    @SerializedName("day")
    private String day;

    @SerializedName("completed")
    private int completed;

    public String getDay() { return day; }
    public int getCompleted() { return completed; }
}
