package com.example.maidbooking.dto.response;

import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.model.TimeSlot;
import java.math.BigDecimal;

public record OccurrenceResponse(Long id,
                                 TimeSlot slot,
                                 BigDecimal price,
                                 OccurrenceStatus status,
                                 BigDecimal refundedAmount) {

    public static OccurrenceResponse from(BookingOccurrence occurrence) {
        return new OccurrenceResponse(
                occurrence.getId(),
                occurrence.slot(),
                occurrence.getPrice(),
                occurrence.getStatus(),
                occurrence.getRefundedAmount());
    }
}
