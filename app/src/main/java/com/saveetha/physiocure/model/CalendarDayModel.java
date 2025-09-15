package com.saveetha.physiocure.model;

public class CalendarDayModel {
    private final String day;
    private final String date;
    private final boolean isFinished;
    private final boolean isToday;

    public CalendarDayModel(String day, String date, boolean isFinished, boolean isToday) {
        this.day = day;
        this.date = date;
        this.isFinished = isFinished;
        this.isToday = isToday;
    }

    public String getDay() {
        return day;
    }

    public String getDate() {
        return date;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public boolean isToday() {
        return isToday;
    }
}
