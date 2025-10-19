package com.example.mb.service;

import com.example.mb.dto.BookingRequest;
import com.example.mb.entity.Booking;
import com.example.mb.entity.ShowTime;
import com.example.mb.entity.Status;
import com.example.mb.entity.UserEntity;
import com.example.mb.repository.BookingRepository;
import com.example.mb.repository.ShowTimeRepository;
import com.example.mb.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    BookingRepository bookingRepository;

    @Mock
    ShowTimeRepository showTimeRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    EmailService emailService;

    @InjectMocks
    BookingService bookingService;

    ShowTime sampleShowTime;
    UserEntity sampleUser;

    @BeforeEach
    void setup() {
        List<String> availableSeats = Arrays.asList("A1", "A2", "A3");
        sampleShowTime = new ShowTime();
        sampleShowTime.setId(1L);
        sampleShowTime.setAvailableSeatsFromList(availableSeats);
        sampleShowTime.setPrice(100.00);

        sampleUser = new UserEntity();
        sampleUser.setId(1L);
        sampleUser.setEmail("user@example.com");
    }

    @Test
    void testCreateBooking_success() {
        BookingRequest request = new BookingRequest();
        request.setShowId(1L);
        request.setUserId(1L);
        request.setSeats(Arrays.asList("A1", "A2"));

        when(showTimeRepository.findById(1L)).thenReturn(Optional.of(sampleShowTime));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.createBooking(request);

        assertEquals(1L, booking.getUserId());
        assertEquals(Status.PENDING, booking.getStatus());
        assertEquals("A1,A2", booking.getBookedSeats());
        assertEquals(200, booking.getAmount());
        assertNotNull(booking.getBookingTime());
        verify(showTimeRepository, times(1)).save(any(ShowTime.class));
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_seatAlreadyBooked_throwsException() {
        BookingRequest request = new BookingRequest();
        request.setShowId(1L);
        request.setUserId(1L);
        request.setSeats(Arrays.asList("A1", "B1")); // B1 not available

        when(showTimeRepository.findById(1L)).thenReturn(Optional.of(sampleShowTime));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookingService.createBooking(request));
        assertTrue(exception.getMessage().contains("already booked"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testConfirm_success() {
        Booking booking = new Booking();
        booking.setId(100L);
        booking.setUserId(1L);
        booking.setStatus(Status.PENDING);

        ShowTime showTime = new ShowTime();
        showTime.setId(1L);
        showTime.setMovie(new com.example.mb.entity.Movie());
        showTime.getMovie().setTitle("Test Movie");
        showTime.setDate(LocalDateTime.now().toLocalDate());
        showTime.setTime(LocalDateTime.now().toLocalTime());
        booking.setShowTime(showTime);

        booking.setBookedSeats("A1,A2");

        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        bookingService.confirm(100L);

        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(bookingCaptor.capture());

        Booking savedBooking = bookingCaptor.getValue();
        assertEquals(Status.CONFIRMED, savedBooking.getStatus());

        verify(emailService).sendBookingConfirmationEmail(
                eq("user@example.com"),
                eq(100L),
                eq("Test Movie"),
                eq("A1,A2"),
                anyString(),
                anyString()
        );
    }

    @Test
    void testConfirm_bookingNotFound_throwsException() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookingService.confirm(999L));
        assertTrue(exception.getMessage().contains("Booking not found"));
    }

    @Test
    void testGetBookingById_success() {
        Booking booking = new Booking();
        booking.setId(1L);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        Booking result = bookingService.getBookingById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetBookingById_notFound_throwsException() {
        when(bookingRepository.findById(10L)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookingService.getBookingById(10L));
        assertTrue(exception.getMessage().contains("Booking not found"));
    }
}
