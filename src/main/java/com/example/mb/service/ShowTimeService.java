//package com.example.mb.service;
//
//import com.example.mb.dto.ShowTimeDTO;
//import com.example.mb.entity.Movie;
//import com.example.mb.entity.ShowTime;
//import com.example.mb.entity.Theater;
//import com.example.mb.repository.MovieRepository;
//import com.example.mb.repository.ShowTimeRepository;
//import com.example.mb.repository.TheaterRepository;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper; // 🔑 NEW IMPORT
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.NoSuchElementException; // Good practice for .orElseThrow()
//
//@Service
//public class ShowTimeService {
//
//    @Autowired
//    private ShowTimeRepository showTimeRepository;
//
//    @Autowired
//    private MovieRepository movieRepository;
//
//    @Autowired
//    private TheaterRepository theaterRepository;
//
//    // 🔑 Inject ObjectMapper for JSON processing
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    // ... (getAll and getByMovieId methods remain the same) ...
////    public List<ShowTime> getAll() {
////
////        return showTimeRepository.findAll();
////
////    }
////
////
////
////    public List<ShowTime> getByMovieId(Long movieId) {
////
////        return showTimeRepository.findByMovieId(movieId);
////
////    }
//
//    @Transactional(readOnly = true) // 🔑 ADD THIS LINE
//    public List<ShowTime> getByMovieId(Long movieId) {
//        // This method queries the database and causes the CLOB read.
//        return showTimeRepository.findByMovieId(movieId);
//    }
//
//    // You should also apply this to the generic getAll() method
//    @Transactional(readOnly = true) // 🔑 ADD THIS LINE
//    public List<ShowTime> getAll() {
//        return showTimeRepository.findAll();
//    }
//    public ShowTime add(ShowTimeDTO dto) {
//        // Use NoSuchElementException or a custom ResourceNotFoundException
//        Movie movie = movieRepository.findById(dto.getMovieId()).orElseThrow(() -> new NoSuchElementException("Movie not found"));
//        Theater theater = theaterRepository.findById(dto.getTheaterId()).orElseThrow(() -> new NoSuchElementException("Theater not found"));
//
//        ShowTime showTime = new ShowTime();
//        showTime.setMovie(movie);
//        showTime.setTheater(theater);
//        showTime.setDate(dto.getDate());
//        showTime.setTime(dto.getTime());
//        showTime.setPrice(dto.getPrice());
//
//        // 1. Seat Generation Logic
//        List<String> seatsList = new ArrayList<>();
//        // Note: Using char based iteration is cleaner for row labels
//        for (char row = 'A'; row < 'A' + theater.getRows(); row++) {
//            for (int col = 1; col <= theater.getCols(); col++) {
//                seatsList.add(String.valueOf(row) + col);
//            }
//        }
//
//        System.out.println("Generated Seats Count: " + seatsList.size()); // Log the count
//
//        // 2. 🔑 CRITICAL FIX: Convert List<String> to a single JSON String
//        try {
//            String availableSeatsJson = objectMapper.writeValueAsString(seatsList);
//            showTime.setAvailableSeats(availableSeatsJson); // Set the JSON string
//        } catch (JsonProcessingException e) {
//            // Log the error and throw a runtime exception if serialization fails
//            System.err.println("Error processing seats JSON: " + e.getMessage());
//            throw new RuntimeException("Failed to initialize available seats for show.", e);
//        }
//
//        return showTimeRepository.save(showTime);
//    }
//
//    // ... (Update and delete similar)
//}



package com.example.mb.service;

import com.example.mb.dto.ShowTimeDTO;
import com.example.mb.entity.Movie;
import com.example.mb.entity.ShowTime;
import com.example.mb.entity.Theater;
import com.example.mb.repository.MovieRepository;
import com.example.mb.repository.ShowTimeRepository;
import com.example.mb.repository.TheaterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShowTimeService {

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(readOnly = true)
    public List<ShowTime> getAll() {
        return showTimeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ShowTime> getByMovieId(Long movieId) {
        return showTimeRepository.findByMovieId(movieId);
    }

    public ShowTime add(ShowTimeDTO dto) {
        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Theater theater = theaterRepository.findById(dto.getTheaterId())
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        ShowTime showTime = new ShowTime();
        showTime.setMovie(movie);
        showTime.setTheater(theater);
        showTime.setDate(dto.getDate());
        showTime.setTime(dto.getTime());
        showTime.setPrice(dto.getPrice()); // Set price

        List<String> seatsList = new ArrayList<>();
        for (char row = 'A'; row < 'A' + theater.getRows(); row++) {
            for (int col = 1; col <= theater.getCols(); col++) {
                seatsList.add(String.valueOf(row) + col);
            }
        }

        try {
            String availableSeatsJson = objectMapper.writeValueAsString(seatsList);
            showTime.setAvailableSeats(availableSeatsJson);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to initialize available seats for show.", e);
        }

        return showTimeRepository.save(showTime);
    }
}