package com.example.maidbooking.service;

import com.example.maidbooking.dto.response.BookingResponse;
import com.example.maidbooking.entity.Booking;
import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.entity.Payment;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.enums.PaymentStatus;
import com.example.maidbooking.exception.InvalidStateTransitionException;
import com.example.maidbooking.repository.PaymentRepository;
import com.example.maidbooking.strategy.cancellation.CancellationPolicy;
import com.example.maidbooking.strategy.payment.PaymentProcessorRegistry;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancellationService {

    private final BookingService bookingService;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessorRegistry processors;
    private final CancellationPolicy cancellationPolicy;
    private final Clock clock;

    @Transactional
    public BookingResponse cancelSeries(Long bookingId) {
        Booking booking = bookingService.lockBooking(bookingId);
        LocalDateTime now = LocalDateTime.now(clock);
        List<BookingOccurrence> cancellable = booking.activeOccurrences().stream()
                .filter(occurrence -> isUpcoming(occurrence, now))
                .toList();
        if (cancellable.isEmpty()) {
            throw new InvalidStateTransitionException("Booking %d has no cancellable occurrences".formatted(bookingId));
        }
        cancellable.forEach(occurrence -> cancel(occurrence, now));
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse cancelOccurrence(Long bookingId, Long occurrenceId) {
        Booking booking = bookingService.lockBooking(bookingId);
        cancel(booking.occurrence(occurrenceId), LocalDateTime.now(clock));
        return BookingResponse.from(booking);
    }

    private void cancel(BookingOccurrence occurrence, LocalDateTime now) {
        occurrence.requireTransitionTo(OccurrenceStatus.CANCELLED);
        requireUpcoming(occurrence, now);
        BigDecimal refund = settleRefund(occurrence, now);
        occurrence.cancel(refund);
    }

    private BigDecimal settleRefund(BookingOccurrence occurrence, LocalDateTime now) {
        if (!occurrence.isConfirmed()) {
            return BigDecimal.ZERO;
        }
        return paymentRepository.findFirstByOccurrenceIdAndStatus(occurrence.getId(), PaymentStatus.SUCCESS)
                .map(payment -> refund(payment, occurrence, now))
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal refund(Payment payment, BookingOccurrence occurrence, LocalDateTime now) {
        BigDecimal amount = cancellationPolicy.refundAmount(occurrence, now);
        if (amount.signum() > 0) {
            String refundTransactionId = processors.get(payment.getMethod()).refund(payment.getTransactionId(), amount);
            payment.refund(amount, refundTransactionId);
        }
        return amount;
    }

    private void requireUpcoming(BookingOccurrence occurrence, LocalDateTime now) {
        if (!isUpcoming(occurrence, now)) {
            throw new InvalidStateTransitionException("Occurrence %d is already over".formatted(occurrence.getId()));
        }
    }

    private boolean isUpcoming(BookingOccurrence occurrence, LocalDateTime now) {
        return occurrence.getEndTime().isAfter(now);
    }
}
