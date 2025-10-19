package com.example.mb.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    private Long userId;         // user making the booking
    private Long showId;         // showtime id
    private List<String> seats;  // seats to book
}
