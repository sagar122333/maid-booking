package com.example.maidbooking.dto.request;

import com.example.maidbooking.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record PaymentRequest(@NotNull PaymentMethod method, Set<Long> occurrenceIds) {

    public PaymentRequest {
        occurrenceIds = occurrenceIds == null ? Set.of() : Set.copyOf(occurrenceIds);
    }
}
