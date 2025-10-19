package com.example.mb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendBookingConfirmationEmail_success() {
        String toEmail = "customer@example.com";
        Long bookingId = 123L;
        String movieTitle = "Example Movie";
        String seats = "A1,A2";
        String showDate = "2025-10-20";
        String showTime = "18:30";

        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendBookingConfirmationEmail(toEmail, bookingId, movieTitle, seats, showDate, showTime);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertEquals(toEmail, sentMessage.getTo()[0]);
        assertEquals("", sentMessage.getFrom());
        assertTrue(sentMessage.getText().contains("Your movie booking (ID: 123) has been successfully confirmed."));
        assertTrue(sentMessage.getText().contains("Movie: Example Movie"));
        assertTrue(sentMessage.getText().contains("Date: 2025-10-20"));
        assertTrue(sentMessage.getText().contains("Time: 18:30"));
        assertTrue(sentMessage.getText().contains("Seats: A1,A2"));
    }

    @Test
    void testSendBookingConfirmationEmail_handlesMailException() {
        doThrow(new MailException("SMTP error") {}).when(mailSender).send(any(SimpleMailMessage.class));

        // This should not throw exception despite mail sending error
        assertDoesNotThrow(() ->
                emailService.sendBookingConfirmationEmail("fail@example.com", 1L, "Movie", "A1", "2025-10-20", "19:00"));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
