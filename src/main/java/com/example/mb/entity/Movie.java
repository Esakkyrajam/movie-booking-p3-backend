package com.example.mb.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String genre;
    private String duration;
    private String rating;
    @Column(name = "poster", length = 5000)
    private String poster;

}