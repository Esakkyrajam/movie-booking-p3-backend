package com.example.mb.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Theater {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String location;
    private int rows;
    private int cols;
    @OneToMany(mappedBy = "theater")
    @JsonIgnore // <-- Add this if you don't need shows when fetching a theater
    private List<Show> shows;
}
