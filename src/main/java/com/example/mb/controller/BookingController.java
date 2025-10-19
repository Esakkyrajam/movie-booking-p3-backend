package com.example.mb.controller;

import com.example.mb.dto.BookingRequest;
import com.example.mb.entity.Booking;
import com.example.mb.security.UserDetailsServiceImpl;
import com.example.mb.security.UserPrincipal;
import com.example.mb.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@RestController
@RequestMapping("/bookings")
@CrossOrigin(origins = "https://moviebookingp3.netlify.app")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);


    @Autowired
    private BookingService bookingService;

//    @GetMapping("/history")
//    public List<Booking> getHistory(@RequestParam Long userId) {
//        // Could call a service method to get bookings by user
//        return bookingService.getBookingsByUserId(userId);
//    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest bookingRequest) {
        System.out.println("gcfvhbjnbgfcdcgfvhfcdxfcgf");
        log.info("Received booking request: {}", bookingRequest);
        try {
            Booking booking = bookingService.createBooking(bookingRequest);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            // Return proper error response instead of letting it throw
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long id) {
        bookingService.confirm(id);
        return ResponseEntity.ok("Booking confirmed successfully");
    }
    // Endpoint to get all bookings for a specific user, with authorization check
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getBookingsByUserId(@PathVariable Long userId, Authentication authentication) {
        // --- FIX: Added Null Check to prevent NPE (your line 62) ---
        if (authentication == null || !authentication.isAuthenticated()) {
            System.err.println("Unauthorized access attempt to /bookings/user/" + userId + ". Authentication object is null or unauthenticated.");
            // Return 401 Unauthorized if the user is not logged in.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        // 2. Authorization Check (Ensures a user can only view their own bookings or if they are an admin)
        if (!userDetails.getId().equals(userId)) {
            System.err.println("Forbidden: User " + userDetails.getId() + " attempted to access bookings for user " + userId);
            // Return 403 Forbidden if the user is logged in but lacks permission.
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // 3. Service Call (Authorization passed)
        List<Booking> bookings = bookingService.getBookingsByUserId(userId);

        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(bookings);
    }
    // Optional: Get booking by ID
    @GetMapping("/{bookingId}")
    public Booking getBooking(@PathVariable Long bookingId) {
        return bookingService.getBookingById(bookingId);
    }
}
