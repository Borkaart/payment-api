package com.example.paymentapi.service;

import com.example.paymentapi.dto.CreatePaymentRequest;
import com.example.paymentapi.dto.PaymentResponse;
import com.example.paymentapi.exception.PaymentNotFoundException;
import com.example.paymentapi.model.Payment;
import com.example.paymentapi.model.PaymentStatus;
import com.example.paymentapi.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        Payment payment = Payment.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.CREATED)
                .build();

        Payment saved = paymentRepository.save(payment);
        return mapToResponse(saved);
    }

    public PaymentResponse getPaymentById(UUID id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));
        return mapToResponse(payment);
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentResponse authorizePayment(UUID id) {
        Payment payment = getEntityById(id);
        
        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new IllegalStateException("Only CREATED payments can be AUTHORIZED. Current status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.AUTHORIZED);
        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse confirmPayment(UUID id) {
        Payment payment = getEntityById(id);

        if (payment.getStatus() != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException("Only AUTHORIZED payments can be CONFIRMED. Current status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.CONFIRMED);
        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse cancelPayment(UUID id) {
        Payment payment = getEntityById(id);

        if (payment.getStatus() == PaymentStatus.CONFIRMED || payment.getStatus() == PaymentStatus.FAILED || payment.getStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("Payment cannot be CANCELLED in status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        return mapToResponse(paymentRepository.save(payment));
    }

    private Payment getEntityById(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
