package com.example.maidbooking.strategy.payment;

import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.exception.InvalidRequestException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PaymentProcessorRegistry {

    private final Map<PaymentMethod, PaymentProcessor> processors;

    public PaymentProcessorRegistry(List<PaymentProcessor> processors) {
        this.processors = processors.stream()
                .collect(Collectors.toUnmodifiableMap(PaymentProcessor::method, Function.identity()));
    }

    public PaymentProcessor get(PaymentMethod method) {
        return Optional.ofNullable(processors.get(method))
                .orElseThrow(() -> new InvalidRequestException("Unsupported payment method: " + method));
    }
}
