package com.example.mb.service;

import com.example.mb.dto.BookingRequest;
import com.example.mb.entity.Booking;
import com.example.mb.entity.ShowTime;
import com.example.mb.entity.Status;
import com.example.mb.entity.UserEntity;
import com.example.mb.repository.BookingRepository;
import com.example.mb.repository.ShowTimeRepository;
import com.example.mb.repository.UserRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;


    @Transactional
    public Booking createBooking(BookingRequest request) {
        if (request.getSeats() == null || request.getSeats().isEmpty()) {
            throw new RuntimeException("No seats selected for booking");
        }

        ShowTime show = showTimeRepository.findById(request.getShowId())
                .orElseThrow(() -> new RuntimeException("Show not found"));

        List<String> availableSeats = show.getAvailableSeatsList();

        for (String seat : request.getSeats()) {
            if (!availableSeats.contains(seat)) {
                throw new RuntimeException("Seat " + seat + " is already booked");
            }
        }

        availableSeats.removeAll(request.getSeats());
        show.setAvailableSeatsFromList(availableSeats);
        showTimeRepository.save(show);

        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setShowTime(show);
        booking.setBookedSeats(String.join(",", request.getSeats()));
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus(Status.PENDING);
        booking.setAmount(request.getSeats().size() * show.getPrice());

        return bookingRepository.save(booking);
    }


    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

//    public void confirm(Long bookingId) {
//        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
//        booking.setStatus(Status.CONFIRMED);
//        bookingRepository.save(booking);
//        System.out.println("Email sent: Booking " + bookingId + " confirmed");
//    }

    @Transactional
    public void confirm(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // 1. Update Booking Status
        booking.setStatus(Status.CONFIRMED);
        bookingRepository.save(booking);

        // 2. Prepare Email Data (Dynamically fetch User Email)
        // --- START CORRECTION ---
        Long customerId = booking.getUserId(); // Get the ID from the Booking entity

        UserEntity user = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + customerId));

        String customerEmail = user.getEmail(); // Get the email from the fetched UserEntity
        // --- END CORRECTION ---

        String movieTitle = booking.getShowTime().getMovie().getTitle();
        String seats = booking.getBookedSeats();
        String showDate = booking.getShowTime().getDate().toString();
        String showTime = booking.getShowTime().getTime().toString();

        // 3. Send Email
        emailService.sendBookingConfirmationEmail(
                customerEmail,
                booking.getId(),
                movieTitle,
                seats,
                showDate,
                showTime
        );
    }
    // In BookingService.java
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

}
