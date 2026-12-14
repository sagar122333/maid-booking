package com.example.maidbooking.service;

import com.example.maidbooking.dto.request.PaymentRequest;
import com.example.maidbooking.dto.response.PaymentResponse;
import com.example.maidbooking.entity.Booking;
import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.entity.Payment;
import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.model.PaymentOutcome;
import com.example.maidbooking.repository.PaymentRepository;
import com.example.maidbooking.strategy.payment.PaymentProcessorRegistry;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final BookingService bookingService;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessorRegistry processors;
    private final Clock clock;

    @Transactional
    public List<PaymentResponse> pay(Long bookingId, PaymentRequest request, String idempotencyKey) {
        Booking booking = bookingService.lockBooking(bookingId);
        List<Payment> replayed = previousPayments(booking, idempotencyKey);
        List<Payment> payments = replayed.isEmpty() ? chargeAll(booking, request, idempotencyKey) : replayed;
        return payments.stream().map(PaymentResponse::from).toList();
    }

    private List<Payment> previousPayments(Booking booking, String idempotencyKey) {
        return Optional.ofNullable(idempotencyKey)
                .map(key -> paymentRepository.findAllByBookingIdAndIdempotencyKey(booking.getId(), key))
                .orElse(List.of());
    }

    private List<Payment> chargeAll(Booking booking, PaymentRequest request, String idempotencyKey) {
        return booking.payableOccurrences(request.occurrenceIds()).stream()
                .map(occurrence -> charge(booking, occurrence, request.method(), idempotencyKey))
                .toList();
    }

    private Payment charge(Booking booking, BookingOccurrence occurrence, PaymentMethod method, String idempotencyKey) {
        PaymentOutcome outcome = processors.get(method).charge(occurrence.getPrice(), "OCCURRENCE-" + occurrence.getId());
        Payment payment = paymentRepository.save(new Payment(
                booking, occurrence, method, outcome, idempotencyKey, LocalDateTime.now(clock)));
        if (outcome.successful()) {
            occurrence.confirm();
        }
        return payment;
    }
}
