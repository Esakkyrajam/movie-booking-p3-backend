package com.example.mb.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
public class Show {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the Movie entity (assuming you have one)
    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;

    // Link to the Theater entity
    @ManyToOne
    @JoinColumn(name = "theater_id")
    private Theater theater;

    private LocalDate date;
    private LocalTime time;
    private double price;

    // Stores the list of available seat identifiers (e.g., "A1,B5,C2")
    // Use @Lob or a JSON/TEXT type for large lists to avoid VARCHAR limits
    @Lob // Maps to a large TEXT field in PostgreSQL/MySQL
    @Column(name = "available_seats")
    private String availableSeats;
}