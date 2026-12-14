package com.example.maidbooking.entity;

import com.example.maidbooking.enums.BookingStatus;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.enums.ServiceType;
import com.example.maidbooking.exception.InvalidStateTransitionException;
import com.example.maidbooking.exception.ResourceNotFoundException;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "maid_id")
    private Maid maid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceType serviceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingType type;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startTime")
    private List<BookingOccurrence> occurrences = new ArrayList<>();

    public Booking(Long customerId, Maid maid, ServiceType serviceType, BookingType type, LocalDateTime createdAt) {
        this.customerId = customerId;
        this.maid = maid;
        this.serviceType = serviceType;
        this.type = type;
        this.createdAt = createdAt;
    }

    public void addOccurrence(BookingOccurrence occurrence) {
        occurrences.add(occurrence);
        occurrence.attachTo(this);
    }

    public BookingStatus status() {
        List<BookingOccurrence> active = activeOccurrences();
        if (active.isEmpty()) {
            return occurrences.stream().allMatch(BookingOccurrence::isExpired) ? BookingStatus.EXPIRED : BookingStatus.CANCELLED;
        }
        return active.stream().allMatch(BookingOccurrence::isConfirmed) ? BookingStatus.CONFIRMED : BookingStatus.PENDING_PAYMENT;
    }

    public BigDecimal totalAmount() {
        return activeOccurrences().stream()
                .map(BookingOccurrence::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<BookingOccurrence> activeOccurrences() {
        return occurrences.stream()
                .filter(occurrence -> OccurrenceStatus.slotHolding().contains(occurrence.getStatus()))
                .toList();
    }

    public BookingOccurrence occurrence(Long occurrenceId) {
        return occurrences.stream()
                .filter(occurrence -> occurrence.getId().equals(occurrenceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Occurrence", occurrenceId));
    }

    public List<BookingOccurrence> payableOccurrences(Collection<Long> requestedIds) {
        List<BookingOccurrence> targets = requestedIds.isEmpty()
                ? occurrences.stream().filter(BookingOccurrence::isPending).toList()
                : requestedIds.stream().map(this::occurrence).toList();
        if (targets.isEmpty()) {
            throw new InvalidStateTransitionException("Booking %d has no occurrences awaiting payment".formatted(id));
        }
        targets.forEach(occurrence -> occurrence.requireTransitionTo(OccurrenceStatus.CONFIRMED));
        return targets;
    }
}
