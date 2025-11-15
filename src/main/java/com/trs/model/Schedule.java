package com.trs.model;

import java.sql.Time;
import java.sql.Date;

public class Schedule {
    private int scheduleId;
    private int movieId;
    private int experienceId;
    private Date showDate;
    private Time showTime;
    private String hallName;

    public Schedule() {
    }

    public Schedule(int scheduleId, int movieId, int experienceId, Date showDate, Time showTime, String hallName) {
        this.scheduleId = scheduleId;
        this.movieId = movieId;
        this.experienceId = experienceId;
        this.showDate = showDate;
        this.showTime = showTime;
        this.hallName = hallName;
    }

    // Getters and Setters
    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getExperienceId() {
        return experienceId;
    }

    public void setExperienceId(int experienceId) {
        this.experienceId = experienceId;
    }

    public Date getShowDate() {
        return showDate;
    }

    public void setShowDate(Date showDate) {
        this.showDate = showDate;
    }

    public Time getShowTime() {
        return showTime;
    }

    public void setShowTime(Time showTime) {
        this.showTime = showTime;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        this.hallName = hallName;
    }
}
