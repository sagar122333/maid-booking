package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.enums.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class UpiPaymentProcessor extends MockPaymentProcessor {

    public UpiPaymentProcessor() {
        super(PaymentMethod.UPI);
    }
}
