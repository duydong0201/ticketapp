package com.example.ticket_app.models;

import java.io.Serializable;

public class Showtime implements Serializable {
    private String id;
    private String movieId;
    private String theaterId;
    private String time;

    public Showtime() {}

    public Showtime(String id, String movieId, String theaterId, String time) {
        this.id = id;
        this.movieId = movieId;
        this.theaterId = theaterId;
        this.time = time;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }
    public String getTheaterId() { return theaterId; }
    public void setTheaterId(String theaterId) { this.theaterId = theaterId; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
