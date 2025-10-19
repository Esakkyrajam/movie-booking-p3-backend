package com.example.mb.service;
// ... imports

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    // ... mailSender and FROM_EMAIL definition ...
    @Autowired
    private JavaMailSender mailSender;


    private static final String FROM_EMAIL = "";

    // ----------------------------------
    // --- UPDATED METHOD SIGNATURE ---
    public void sendBookingConfirmationEmail(
            String toEmail,
            Long bookingId,
            String movieTitle,
            String seats,
            String showDate,   // <-- New Parameter
            String showTime    // <-- New Parameter
    ) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            // ... setFrom, setTo, setSubject ...
            message.setFrom(FROM_EMAIL); // if you set a static from email
            message.setTo(toEmail);      // This line must be present

            // --- UPDATED EMAIL BODY TEXT ---
            String text = String.format(
                    "Dear Customer,\n\n" +
                            "Your movie booking (ID: %d) has been successfully confirmed.\n\n" +
                            "Movie: %s\n" +
                            "Date: %s\n" + // <-- Included Date
                            "Time: %s\n" + // <-- Included Time
                            "Seats: %s\n\n" +
                            "Please show this confirmation at the theater.\n\n" +
                            "Thank you for choosing our service!",
                    bookingId, movieTitle, showDate, showTime, seats // <-- New variables in format list
            );

            message.setText(text);

            mailSender.send(message);
            System.out.println("Email sent successfully to: " + toEmail);
        } catch (MailException e) {
            System.err.println("Failed to send email to " + toEmail + ". Error: " + e.getMessage());
        }
    }
}