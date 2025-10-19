package com.example.mb.service;

import com.example.mb.entity.Booking;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setup() {
        // Inject the Stripe API key into private field
        ReflectionTestUtils.setField(paymentService, "stripeApiKey", "sk_test_dummyApiKey");
        paymentService.init();
    }

    @Test
    void testCreatePaymentIntent_success() throws Exception {
        Booking booking = new Booking();
        booking.setAmount(250.0);

        when(bookingService.getBookingById(1L)).thenReturn(booking);

        // Mock static method PaymentIntent.create using Mockito mockStatic
        try (MockedStatic<PaymentIntent> mockedPaymentIntent = mockStatic(PaymentIntent.class)) {
            PaymentIntent mockPaymentIntent = mock(PaymentIntent.class);
            when(mockPaymentIntent.getClientSecret()).thenReturn("dummy_client_secret");
            mockedPaymentIntent.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)))
                    .thenReturn(mockPaymentIntent);

            String clientSecret = paymentService.createPaymentIntent(1L);

            assertEquals("dummy_client_secret", clientSecret);

            mockedPaymentIntent.verify(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)), times(1));
        }
    }



    @Test
    void testConfirmPayment_callsBookingServiceConfirm() {
        doNothing().when(bookingService).confirm(1L);

        paymentService.confirmPayment(1L);

        verify(bookingService, times(1)).confirm(1L);
    }
}
