package com.example.mb.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.antlr.v4.runtime.misc.NotNull;
import org.hibernate.annotations.OptimisticLockType;
import org.hibernate.annotations.OptimisticLocking;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@OptimisticLocking(type = OptimisticLockType.VERSION)
public class ShowTime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Movie movie;

    @ManyToOne
    private Theater theater;

    private LocalDate date;
    private LocalTime time;

    @Lob // For large text data
    @Column(name = "available_seats")
    private String availableSeats;

    @Column(nullable = false)
    private Double price;

//    private double price;

    @Version
    private Long version;



    public List<String> getAvailableSeatsList() {
        try {
            if (availableSeats == null || availableSeats.isEmpty()) return new ArrayList<>();
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(availableSeats, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse available seats", e);
        }
    }

    public void setAvailableSeatsFromList(List<String> seats) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.availableSeats = mapper.writeValueAsString(seats);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize seats", e);
        }
    }



}
