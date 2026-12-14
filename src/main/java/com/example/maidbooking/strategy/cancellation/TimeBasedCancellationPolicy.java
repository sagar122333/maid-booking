package com.example.maidbooking.strategy.cancellation;

import com.example.maidbooking.config.CancellationProperties;
import com.example.maidbooking.entity.BookingOccurrence;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TimeBasedCancellationPolicy implements CancellationPolicy {

    private static final int FULL_REFUND_PERCENT = 100;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final CancellationProperties properties;

    @Override
    public BigDecimal refundAmount(BookingOccurrence occurrence, LocalDateTime now) {
        Duration untilStart = Duration.between(now, occurrence.getStartTime());
        return occurrence.getPrice()
                .multiply(BigDecimal.valueOf(refundPercent(untilStart)))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private int refundPercent(Duration untilStart) {
        if (untilStart.compareTo(properties.fullRefundWindow()) >= 0) {
            return FULL_REFUND_PERCENT;
        }
        if (untilStart.compareTo(properties.partialRefundWindow()) >= 0) {
            return properties.partialRefundPercent();
        }
        return 0;
    }
}
