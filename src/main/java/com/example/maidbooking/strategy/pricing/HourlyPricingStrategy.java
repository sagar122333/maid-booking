package com.example.maidbooking.strategy.pricing;

import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.model.TimeSlot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class HourlyPricingStrategy implements PricingStrategy {

    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    @Override
    public BigDecimal priceFor(Maid maid, TimeSlot slot) {
        return maid.getHourlyRate()
                .multiply(BigDecimal.valueOf(slot.duration().toMinutes()))
                .divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
    }
}
