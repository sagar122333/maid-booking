package com.example.maidbooking.strategy.cancellation;

import com.example.maidbooking.entity.BookingOccurrence;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CancellationPolicy {

    BigDecimal refundAmount(BookingOccurrence occurrence, LocalDateTime now);
}
