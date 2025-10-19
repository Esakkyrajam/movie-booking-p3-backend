package com.example.mb.service;// ShowService.java

import com.example.mb.entity.Show;
import com.example.mb.entity.Theater;
import com.example.mb.exceptions.ResourceNotFoundException;
import com.example.mb.repository.ShowRepository;
import com.example.mb.repository.TheaterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShowService {

    @Autowired
    private ShowRepository showRepository;

    // Assuming you have a way to fetch Theater by ID or it's attached to the DTO
    @Autowired
    private TheaterRepository theaterRepository;

    public Show createShow(Show show) {
        // 1. Ensure the Theater object is fully loaded (especially rows and cols)
        Theater theater = theaterRepository.findById(show.getTheater().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found"));
        show.setTheater(theater); // Ensure the full Theater object is attached

        // 2. GENERATE AND SET AVAILABLE SEATS
        List<String> allSeats = new ArrayList<>();
        for (char row = 'A'; row < 'A' + theater.getRows(); row++) {
            for (int col = 1; col <= theater.getCols(); col++) {
                allSeats.add(String.valueOf(row) + col);
            }
        }

        // 3. Convert the List to a JSON string
        // NOTE: Use your preferred JSON library (Jackson is usually default in Spring Boot)
        try {
            ObjectMapper mapper = new ObjectMapper(); // Using Jackson
            String availableSeatsJson = mapper.writeValueAsString(allSeats);
            show.setAvailableSeats(availableSeatsJson);
        } catch (JsonProcessingException e) {
            // Handle error if JSON serialization fails
            e.printStackTrace();
            throw new RuntimeException("Failed to serialize seats.", e);
        }

        // 4. Save the fully initialized Show entity
        return showRepository.save(show);
    }

    // ... other service methods
}