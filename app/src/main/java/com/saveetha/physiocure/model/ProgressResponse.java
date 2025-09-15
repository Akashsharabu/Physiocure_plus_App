package com.saveetha.physiocure.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProgressResponse {
    @SerializedName("status")
    private boolean status;

    @SerializedName("summary")
    private ProgressSummary summary;

    @SerializedName("chart")
    private List<ChartData> chart;

    public boolean isStatus() { return status; }
    public ProgressSummary getSummary() { return summary; }
    public List<ChartData> getChart() { return chart; }
}







