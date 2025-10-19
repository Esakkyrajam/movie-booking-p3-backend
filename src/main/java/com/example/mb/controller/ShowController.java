//package com.example.mb.controller;
//
//import com.example.mb.dto.BookingRequest;
//import com.example.mb.dto.ShowTimeDTO;
//import com.example.mb.entity.Booking;
//import com.example.mb.entity.Show;
//import com.example.mb.entity.ShowTime;
//import com.example.mb.entity.Status;
//import com.example.mb.repository.BookingRepository;
//import com.example.mb.repository.ShowRepository;
//import com.example.mb.service.ShowTimeService;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/shows")
//@CrossOrigin(origins = "http://localhost:5173")
//public class ShowController {
//
//    @Autowired
//    private ShowTimeService showTimeService;
//
//
//    private final ShowRepository showRepository;
//    private final BookingRepository bookingRepository;
//    private final ObjectMapper objectMapper; // Helper for JSON serialization/deserialization
//
//    public ShowController(ShowRepository showRepository, BookingRepository bookingRepository) {
//        this.showRepository = showRepository;
//        this.bookingRepository = bookingRepository;
//        this.objectMapper = new ObjectMapper();
//    }
//
//    @GetMapping
//    public List<ShowTime> getAll() {
//        return showTimeService.getAll();
//    }
//
//    @GetMapping("/movie/{movieId}")
//    public List<ShowTime> getByMovie(@PathVariable Long movieId) {
//        return showTimeService.getByMovieId(movieId);
//    }
//
//    @PostMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public ShowTime add(@RequestBody ShowTimeDTO dto) {
//        return showTimeService.add(dto);
//    }
//
//    // Add update/delete
//
//    @PostMapping("/book")
//    @Transactional // Ensures atomicity: seats are updated AND booking is created
//    public ResponseEntity<?> createBooking(@RequestBody BookingRequest bookingRequest) {
//
//        // 1. Find the Show
//        Show show = showRepository.findById(bookingRequest.getShowId())
//                .orElseThrow(() -> new RuntimeException("Show not found"));
//
//        // 2. Lock and Update Available Seats (Critical Step)
//        try {
//            // Deserialize the available seats string into a List of strings
//            List<String> currentAvailableSeats =
//                    objectMapper.readValue(show.getAvailableSeats(), new TypeReference<List<String>>() {});
//
//            // Filter out the booked seats from the available list
//            List<String> seatsToBook = bookingRequest.getSeats();
//            List<String> newAvailableSeats = currentAvailableSeats.stream()
//                    .filter(seat -> !seatsToBook.contains(seat))
//                    .collect(Collectors.toList());
//
//            // Simple check: make sure all requested seats were actually available
//            if (newAvailableSeats.size() != currentAvailableSeats.size() - seatsToBook.size()) {
//                return ResponseEntity.badRequest().body("One or more selected seats were already taken.");
//            }
//
//            // Update the show's available seats
//            show.setAvailableSeats(objectMapper.writeValueAsString(newAvailableSeats));
//            showRepository.save(show);
//
//            // 3. Create the Booking Record
//            Booking newBooking = new Booking();
//            newBooking.setUserId(bookingRequest.getUserId());
//            newBooking.setShow(show);
//            newBooking.setBookedSeats(String.join(",", seatsToBook)); // Store as a comma-separated string
//            newBooking.setBookingTime(LocalDateTime.now());
//            newBooking.setStatus(Status.PENDING); // Status starts as PENDING until payment
//            newBooking.setAmount(seatsToBook.size() * show.getPrice());
//
//            Booking savedBooking = bookingRepository.save(newBooking);
//
//            return ResponseEntity.ok(savedBooking);
//
//        } catch (JsonProcessingException e) {
//            // This should not happen if the data is consistent
//            throw new RuntimeException("Error processing JSON seat data.", e);
//        }
//    }
//}


package com.example.mb.controller;

import com.example.mb.dto.BookingRequest;
import com.example.mb.dto.ShowTimeDTO;
import com.example.mb.entity.Booking;
import com.example.mb.entity.ShowTime;
import com.example.mb.entity.Status;
import com.example.mb.repository.BookingRepository;
import com.example.mb.repository.ShowTimeRepository;
import com.example.mb.service.ShowTimeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/shows")
@CrossOrigin(origins = "https://moviebookingp3.netlify.app")
public class ShowController {

    @Autowired
    private ShowTimeService showTimeService;

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping
    public List<ShowTime> getAll() {
        return showTimeService.getAll();
    }

    @GetMapping("/movie/{movieId}")
    public List<ShowTime> getByMovie(@PathVariable Long movieId) {
        return showTimeService.getByMovieId(movieId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ShowTime add(@RequestBody ShowTimeDTO dto) {
        return showTimeService.add(dto);
    }
}