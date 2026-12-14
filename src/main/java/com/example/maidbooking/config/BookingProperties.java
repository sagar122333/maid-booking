package com.example.maidbooking.config;

import jakarta.validation.constraints.Positive;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("maid.booking")
public record BookingProperties(@DefaultValue("15m") Duration paymentHold,
                                @DefaultValue("365") @Positive int recurrenceHorizonDays) {
}
