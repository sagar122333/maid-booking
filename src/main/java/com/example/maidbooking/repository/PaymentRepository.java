package com.example.maidbooking.repository;

import com.example.maidbooking.entity.Payment;
import com.example.maidbooking.enums.PaymentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByBookingIdAndIdempotencyKey(Long bookingId, String idempotencyKey);

    Optional<Payment> findFirstByOccurrenceIdAndStatus(Long occurrenceId, PaymentStatus status);
}
