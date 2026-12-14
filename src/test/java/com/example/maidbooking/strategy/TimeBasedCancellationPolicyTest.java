package com.example.maidbooking.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.maidbooking.config.CancellationProperties;
import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.model.TimeSlot;
import com.example.maidbooking.strategy.cancellation.TimeBasedCancellationPolicy;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TimeBasedCancellationPolicyTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 10, 10, 0);

    private final TimeBasedCancellationPolicy policy =
            new TimeBasedCancellationPolicy(new CancellationProperties(Duration.ofHours(24), Duration.ofHours(4), 50));

    @ParameterizedTest
    @CsvSource({"48,600.00", "24,600.00", "10,300.00", "4,300.00", "3,0.00", "1,0.00"})
    void refundDependsOnTimeLeftBeforeStart(long hoursBeforeStart, String expectedRefund) {
        BookingOccurrence occurrence = new BookingOccurrence(
                TimeSlot.of(NOW.plusHours(hoursBeforeStart), Duration.ofHours(1)), new BigDecimal("600.00"));

        assertThat(policy.refundAmount(occurrence, NOW)).isEqualByComparingTo(expectedRefund);
    }
}
