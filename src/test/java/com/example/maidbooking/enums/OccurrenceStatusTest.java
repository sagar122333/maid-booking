package com.example.maidbooking.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OccurrenceStatusTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING_PAYMENT,CONFIRMED,true",
            "PENDING_PAYMENT,CANCELLED,true",
            "PENDING_PAYMENT,EXPIRED,true",
            "CONFIRMED,CANCELLED,true",
            "CONFIRMED,EXPIRED,false",
            "CONFIRMED,PENDING_PAYMENT,false",
            "CANCELLED,CONFIRMED,false",
            "EXPIRED,CONFIRMED,false"
    })
    void transitionsFollowTheLifecycle(OccurrenceStatus from, OccurrenceStatus to, boolean allowed) {
        assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @CsvSource({"PENDING_PAYMENT,true", "CONFIRMED,true", "CANCELLED,false", "EXPIRED,false"})
    void onlyLiveOccurrencesHoldTheSlot(OccurrenceStatus status, boolean holds) {
        assertThat(OccurrenceStatus.slotHolding().contains(status)).isEqualTo(holds);
    }
}
