package com.saveetha.physiocure.model;

public class VideoModel {
    private int id;
    private String title;
    private String description;
    private String video_url;
    private String thumbnail_url;
    private int day;
    private int duration_minutes;
    private int played_seconds;
    private int total_seconds;
    private int remaining_seconds;
    private int is_completed;
    private boolean is_locked;

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getVideo_url() { return video_url; }
    public String getThumbnail_url() { return thumbnail_url; }
    public int getDay() { return day; }
    public int getDuration_minutes() { return duration_minutes; }
    public int getPlayed_seconds() { return played_seconds; }
    public int getTotal_seconds() { return total_seconds; }
    public int getRemaining_seconds() { return remaining_seconds; }
    public int getIs_completed() { return is_completed; }
    public boolean isIs_locked() { return is_locked; }
}
