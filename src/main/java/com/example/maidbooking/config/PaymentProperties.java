package com.example.maidbooking.config;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("maid.payment")
public record PaymentProperties(@DefaultValue("50000") BigDecimal walletLimit) {
}
