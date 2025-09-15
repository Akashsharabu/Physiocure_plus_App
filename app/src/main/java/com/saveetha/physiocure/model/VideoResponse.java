package com.saveetha.physiocure.model;

import java.util.List;

public class VideoResponse {
    private boolean status;
    private String message;
    private List<VideoModel> videos;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public List<VideoModel> getVideos() { return videos; }
}
