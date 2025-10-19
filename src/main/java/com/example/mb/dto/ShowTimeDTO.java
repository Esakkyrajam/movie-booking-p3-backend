package com.example.mb.dto;

import com.example.mb.entity.ShowTime;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ShowTimeDTO {
    private Long movieId;
    private Long theaterId;
    private LocalDate date;
    private LocalTime time;
    private Double price;




}