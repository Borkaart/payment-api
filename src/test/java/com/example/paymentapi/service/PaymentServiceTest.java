package com.example.paymentapi.service;

import com.example.paymentapi.dto.CreatePaymentRequest;
import com.example.paymentapi.dto.PaymentResponse;
import com.example.paymentapi.exception.PaymentNotFoundException;
import com.example.paymentapi.model.Payment;
import com.example.paymentapi.model.PaymentStatus;
import com.example.paymentapi.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private UUID paymentId;
    private Payment payment;

    @BeforeEach
    void setUp() {
        paymentId = UUID.randomUUID();
        payment = Payment.builder()
                .id(paymentId)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .status(PaymentStatus.CREATED)
                .build();
    }

    @Test
    void createPayment_ShouldReturnCreatedPayment() {
        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("USD");

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponse response = paymentService.createPayment(request);

        assertNotNull(response);
        assertEquals(PaymentStatus.CREATED, response.getStatus());
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void authorizePayment_ShouldTransitionFromCreatedToAuthorized() {
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponse response = paymentService.authorizePayment(paymentId);

        assertEquals(PaymentStatus.AUTHORIZED, response.getStatus());
    }

    @Test
    void authorizePayment_ShouldThrowException_WhenStatusIsNotCreated() {
        payment.setStatus(PaymentStatus.AUTHORIZED);
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        assertThrows(IllegalStateException.class, () -> paymentService.authorizePayment(paymentId));
    }

    @Test
    void confirmPayment_ShouldTransitionFromAuthorizedToConfirmed() {
        payment.setStatus(PaymentStatus.AUTHORIZED);
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponse response = paymentService.confirmPayment(paymentId);

        assertEquals(PaymentStatus.CONFIRMED, response.getStatus());
    }

    @Test
    void confirmPayment_ShouldThrowException_WhenStatusIsNotAuthorized() {
        payment.setStatus(PaymentStatus.CREATED);
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        assertThrows(IllegalStateException.class, () -> paymentService.confirmPayment(paymentId));
    }

    @Test
    void cancelPayment_ShouldTransitionToCancelled() {
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponse response = paymentService.cancelPayment(paymentId);

        assertEquals(PaymentStatus.CANCELLED, response.getStatus());
    }

    @Test
    void getPaymentById_ShouldThrowException_WhenNotFound() {
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class, () -> paymentService.getPaymentById(paymentId));
    }
}
