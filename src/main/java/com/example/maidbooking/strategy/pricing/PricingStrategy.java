package com.example.maidbooking.strategy.pricing;

import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.model.TimeSlot;
import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal priceFor(Maid maid, TimeSlot slot);
}
