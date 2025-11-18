package com.trs.model;

import java.sql.Date;
import java.sql.Time;

public class MovieSchedule {
    private int scheduleId;
    private int movieId;
    private String movieTitle;
    private String genre;
    private int duration;
    private String rating;
    private int experienceId;
    private String experienceName;
    private Date showDate;
    private Time showTime;
    private String hallName;
    private boolean hasAvailableSeats;

    public MovieSchedule() {
    }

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

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public int getExperienceId() {
        return experienceId;
    }

    public void setExperienceId(int experienceId) {
        this.experienceId = experienceId;
    }

    public String getExperienceName() {
        return experienceName;
    }

    public void setExperienceName(String experienceName) {
        this.experienceName = experienceName;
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

    public boolean isHasAvailableSeats() {
        return hasAvailableSeats;
    }

    public void setHasAvailableSeats(boolean hasAvailableSeats) {
        this.hasAvailableSeats = hasAvailableSeats;
    }

    @Override
    public String toString() {
        return movieTitle + " - " + experienceName + " - " + showTime + " (" + hallName + ")";
    }
}
