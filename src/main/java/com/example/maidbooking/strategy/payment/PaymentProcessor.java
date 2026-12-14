package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.model.PaymentOutcome;
import java.math.BigDecimal;

public interface PaymentProcessor {

    PaymentMethod method();

    PaymentOutcome charge(BigDecimal amount, String reference);

    String refund(String transactionId, BigDecimal amount);
}
