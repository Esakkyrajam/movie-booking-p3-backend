package com.example.mb.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the User entity (assuming User ID 1 in frontend is linked here)
//     @ManyToOne
//     @JoinColumn(name = "user_data")
//     private UserEntity user;
    private Long userId; // For simplicity
//
//    @ManyToOne
//    @JoinColumn(name = "show_id")
//    private Show show;

    @ManyToOne
    @JoinColumn(name = "show_time_id")
    private ShowTime showTime;


    // Stores the seats booked (e.g., "A1,A2,A3")
    @Lob
    @Column(name = "booked_seats")
    private String bookedSeats;

    private LocalDateTime bookingTime;

    @Enumerated(EnumType.STRING)
    private Status status; // PENDING, CONFIRMED, CANCELLED

    private double amount;
}