package com.example.maidbooking.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("maid.cancellation")
public record CancellationProperties(@DefaultValue("24h") Duration fullRefundWindow,
                                     @DefaultValue("4h") Duration partialRefundWindow,
                                     @DefaultValue("50") @Min(0) @Max(100) int partialRefundPercent) {
}
