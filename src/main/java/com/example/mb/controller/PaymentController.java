package com.example.mb.controller;

import com.example.mb.service.PaymentService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
@CrossOrigin(origins = "https://moviebookingp3.netlify.app")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-intent/{bookingId}")
    public String createPaymentIntent(@PathVariable Long bookingId) throws StripeException {
        return paymentService.createPaymentIntent(bookingId);
    }

    // Frontend calls after confirm, or webhook, but for simplicity, assume frontend calls after success
    @PostMapping("/confirm/{bookingId}")
    public void confirm(@PathVariable Long bookingId) {
        paymentService.confirmPayment(bookingId);
    }
}