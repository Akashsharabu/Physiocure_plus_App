package com.saveetha.physiocure.model;

public class UpdateProgressRequest {
    private int user_id;
    private String category;
    private int video_id;
    private int played_seconds;
    private int total_seconds;
    private int is_completed;

    public UpdateProgressRequest(int user_id, String category, int video_id,
                                 int played_seconds, int total_seconds, int is_completed) {
        this.user_id = user_id;
        this.category = category;
        this.video_id = video_id;
        this.played_seconds = played_seconds;
        this.total_seconds = total_seconds;
        this.is_completed = is_completed;
    }
}
