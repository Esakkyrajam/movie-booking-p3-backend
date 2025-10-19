package com.example.mb.dto;

import com.example.mb.entity.Movie;
import com.example.mb.entity.Theater;
import com.example.mb.entity.ShowTime;

public class ShowTimeResponseDTO {

    private Long id;

    // 🔑 Use the actual Entity types if you don't have DTOs for them
    private Movie movie;
    private Theater theater;

    private String date;
    private String time;
    private String availableSeats;

    // 🔑 Price field to be included in the JSON response
    private Double price;

    // Default no-args constructor (required for JSON serialization)
    public ShowTimeResponseDTO() {}

    // Constructor/Mapping logic to populate fields:
    public ShowTimeResponseDTO(ShowTime showTime) {
        this.id = showTime.getId();
        this.date = showTime.getDate().toString();
        this.time = showTime.getTime().toString();
        this.availableSeats = showTime.getAvailableSeats();

        // Map nested entity objects
        this.movie = showTime.getMovie();
        this.theater = showTime.getTheater();

        // 🔑 FIX: Get the price from the associated Movie entity
//        if (showTime.getMovie() != null) {
//            // NOTE: Change getPrice() to match the actual method name on your Movie entity
//            this.price = showTime.getMovie().getPrice();
//        } else {
//            this.price = null; // Or set a default value like 0.00
//        }
    }

    // ----------------------------------------------------
    // 🔑 Getters and Setters (Required for Jackson Serialization)
    // ----------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Theater getTheater() {
        return theater;
    }

    public void setTheater(Theater theater) {
        this.theater = theater;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(String availableSeats) {
        this.availableSeats = availableSeats;
    }

    // Crucial Getter/Setter for the Price field
    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}