package com.example.maidbooking.dto.response;

import com.example.maidbooking.entity.Payment;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.enums.PaymentStatus;
import java.math.BigDecimal;

public record PaymentResponse(Long id,
                              Long bookingId,
                              Long occurrenceId,
                              PaymentMethod method,
                              BigDecimal amount,
                              PaymentStatus status,
                              String transactionId,
                              String failureReason,
                              OccurrenceStatus occurrenceStatus) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getOccurrence().getId(),
                payment.getMethod(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getFailureReason(),
                payment.getOccurrence().getStatus());
    }
}
