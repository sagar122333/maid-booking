package com.example.maidbooking.enums;

import java.util.EnumSet;
import java.util.Set;

public enum OccurrenceStatus {
    PENDING_PAYMENT,
    CONFIRMED,
    CANCELLED,
    EXPIRED;

    public Set<OccurrenceStatus> allowedTransitions() {
        return switch (this) {
            case PENDING_PAYMENT -> EnumSet.of(CONFIRMED, CANCELLED, EXPIRED);
            case CONFIRMED -> EnumSet.of(CANCELLED);
            case CANCELLED, EXPIRED -> EnumSet.noneOf(OccurrenceStatus.class);
        };
    }

    public boolean canTransitionTo(OccurrenceStatus next) {
        return allowedTransitions().contains(next);
    }

    public static Set<OccurrenceStatus> slotHolding() {
        return EnumSet.of(PENDING_PAYMENT, CONFIRMED);
    }
}
