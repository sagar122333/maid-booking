package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.config.PaymentProperties;
import com.example.maidbooking.enums.PaymentMethod;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class WalletPaymentProcessor extends MockPaymentProcessor {

    private final BigDecimal walletLimit;

    public WalletPaymentProcessor(PaymentProperties properties) {
        super(PaymentMethod.WALLET);
        this.walletLimit = properties.walletLimit();
    }

    @Override
    protected boolean accepts(BigDecimal amount) {
        return amount.compareTo(walletLimit) <= 0;
    }

    @Override
    protected String declineReason() {
        return "Insufficient wallet balance";
    }
}
