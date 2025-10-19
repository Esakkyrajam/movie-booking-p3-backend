package com.example.mb.controller;

import com.example.mb.dto.BookingRequest;
import com.example.mb.entity.Booking;
import com.example.mb.security.UserPrincipal;
import com.example.mb.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private BookingController bookingController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateBooking_success() {
        BookingRequest request = new BookingRequest();
        // Set fields as needed for test here

        Booking booking = new Booking();
        booking.setId(1L);

        when(bookingService.createBooking(request)).thenReturn(booking);

        ResponseEntity<?> response = bookingController.createBooking(request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(booking, response.getBody());

        verify(bookingService).createBooking(request);
    }

    @Test
    void testCreateBooking_failure() {
        BookingRequest request = new BookingRequest();
        when(bookingService.createBooking(request)).thenThrow(new RuntimeException("Seat unavailable"));

        ResponseEntity<?> response = bookingController.createBooking(request);

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertEquals("Seat unavailable", body.get("message"));

        verify(bookingService).createBooking(request);
    }

    @Test
    void testConfirmBooking_callsService() {
        doNothing().when(bookingService).confirm(10L);

        ResponseEntity<?> response = bookingController.confirmBooking(10L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Booking confirmed successfully", response.getBody());

        verify(bookingService).confirm(10L);
    }

    @Test
    void testGetBookingsByUserId_authorizedUser_hasBookings() {
        Long userId = 5L;
        UserPrincipal userPrincipal = mock(UserPrincipal.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getId()).thenReturn(userId);

        List<Booking> bookings = Arrays.asList(new Booking(), new Booking());
        when(bookingService.getBookingsByUserId(userId)).thenReturn(bookings);

        ResponseEntity<List<Booking>> response = bookingController.getBookingsByUserId(userId, authentication);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(bookings, response.getBody());

        verify(bookingService).getBookingsByUserId(userId);
    }

    @Test
    void testGetBookingsByUserId_unauthenticated() {
        ResponseEntity<List<Booking>> response = bookingController.getBookingsByUserId(1L, null);
        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    void testGetBookingsByUserId_forbiddenUser() {
        Long userId = 5L;
        UserPrincipal userPrincipal = mock(UserPrincipal.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getId()).thenReturn(10L); // different user id

        ResponseEntity<List<Booking>> response = bookingController.getBookingsByUserId(userId, authentication);

        assertEquals(403, response.getStatusCodeValue());
    }

    @Test
    void testGetBookingsByUserId_noBookingsFound() {
        Long userId = 5L;
        UserPrincipal userPrincipal = mock(UserPrincipal.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getId()).thenReturn(userId);
        when(bookingService.getBookingsByUserId(userId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<Booking>> response = bookingController.getBookingsByUserId(userId, authentication);

        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testGetBooking_returnsBooking() {
        Booking booking = new Booking();
        booking.setId(123L);

        when(bookingService.getBookingById(123L)).thenReturn(booking);

        Booking result = bookingController.getBooking(123L);

        assertEquals(booking, result);
        verify(bookingService).getBookingById(123L);
    }
}
