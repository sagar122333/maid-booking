package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.model.PaymentOutcome;
import java.math.BigDecimal;
import java.util.UUID;

public abstract class MockPaymentProcessor implements PaymentProcessor {

    private final PaymentMethod method;

    protected MockPaymentProcessor(PaymentMethod method) {
        this.method = method;
    }

    @Override
    public PaymentMethod method() {
        return method;
    }

    @Override
    public PaymentOutcome charge(BigDecimal amount, String reference) {
        return accepts(amount) ? PaymentOutcome.success(newTransactionId("CHG")) : PaymentOutcome.failure(declineReason());
    }

    @Override
    public String refund(String transactionId, BigDecimal amount) {
        return newTransactionId("RFD");
    }

    protected boolean accepts(BigDecimal amount) {
        return true;
    }

    protected String declineReason() {
        return "Payment declined";
    }

    private String newTransactionId(String prefix) {
        return "%s-%s-%s".formatted(method, prefix, UUID.randomUUID());
    }
}
