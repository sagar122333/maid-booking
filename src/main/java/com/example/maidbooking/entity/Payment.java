package com.example.maidbooking.entity;

import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.enums.PaymentStatus;
import com.example.maidbooking.exception.InvalidStateTransitionException;
import com.example.maidbooking.model.PaymentOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(columnNames = {"occurrence_id", "idempotency_key"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "occurrence_id")
    private BookingOccurrence occurrence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PaymentMethod method;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    private String transactionId;

    private String refundTransactionId;

    private String failureReason;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Payment(Booking booking,
                   BookingOccurrence occurrence,
                   PaymentMethod method,
                   PaymentOutcome outcome,
                   String idempotencyKey,
                   LocalDateTime createdAt) {
        this.booking = booking;
        this.occurrence = occurrence;
        this.method = method;
        this.amount = occurrence.getPrice();
        this.status = outcome.successful() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        this.transactionId = outcome.transactionId();
        this.failureReason = outcome.failureReason();
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
    }

    public void refund(BigDecimal refundAmount, String refundTransactionId) {
        if (status != PaymentStatus.SUCCESS && status != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new InvalidStateTransitionException("Payment %d cannot be refunded while %s".formatted(id, status));
        }
        if (refundAmount.compareTo(amount.subtract(refundedAmount)) > 0) {
            throw new InvalidStateTransitionException("Refund exceeds the refundable balance of payment %d".formatted(id));
        }
        this.refundedAmount = refundedAmount.add(refundAmount);
        this.refundTransactionId = refundTransactionId;
        this.status = refundedAmount.compareTo(amount) == 0 ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
    }
}
