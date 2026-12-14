package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.enums.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentProcessor extends MockPaymentProcessor {

    public CardPaymentProcessor() {
        super(PaymentMethod.CARD);
    }
}
