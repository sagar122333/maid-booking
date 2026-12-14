package com.example.maidbooking.entity;

import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.exception.InvalidStateTransitionException;
import com.example.maidbooking.model.TimeSlot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "booking_occurrences", indexes = @Index(name = "idx_occurrence_window", columnList = "start_time, end_time, status"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookingOccurrence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OccurrenceStatus status = OccurrenceStatus.PENDING_PAYMENT;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    public BookingOccurrence(TimeSlot slot, BigDecimal price) {
        this.startTime = slot.start();
        this.endTime = slot.end();
        this.price = price;
    }

    public TimeSlot slot() {
        return new TimeSlot(startTime, endTime);
    }

    public boolean isPending() {
        return status == OccurrenceStatus.PENDING_PAYMENT;
    }

    public boolean isConfirmed() {
        return status == OccurrenceStatus.CONFIRMED;
    }

    public boolean isCancelled() {
        return status == OccurrenceStatus.CANCELLED;
    }

    public boolean isExpired() {
        return status == OccurrenceStatus.EXPIRED;
    }

    public void requireTransitionTo(OccurrenceStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStateTransitionException("Occurrence %d cannot move from %s to %s".formatted(id, status, next));
        }
    }

    public void confirm() {
        transitionTo(OccurrenceStatus.CONFIRMED);
    }

    public void expire() {
        transitionTo(OccurrenceStatus.EXPIRED);
    }

    public void cancel(BigDecimal refundAmount) {
        transitionTo(OccurrenceStatus.CANCELLED);
        this.refundedAmount = refundAmount;
    }

    void attachTo(Booking booking) {
        this.booking = booking;
    }

    private void transitionTo(OccurrenceStatus next) {
        requireTransitionTo(next);
        this.status = next;
    }
}
