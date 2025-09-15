package com.saveetha.physiocure.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    private boolean status;
    private String message;
    private UserModel user;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public UserModel getUser() { return user; }
}
