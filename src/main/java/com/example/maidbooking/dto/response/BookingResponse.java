package com.example.maidbooking.dto.response;

import com.example.maidbooking.entity.Booking;
import com.example.maidbooking.enums.BookingStatus;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.enums.ServiceType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(Long id,
                              Long customerId,
                              Long maidId,
                              String maidName,
                              ServiceType serviceType,
                              BookingType type,
                              BookingStatus status,
                              BigDecimal totalAmount,
                              LocalDateTime createdAt,
                              List<OccurrenceResponse> occurrences) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getCustomerId(),
                booking.getMaid().getId(),
                booking.getMaid().getName(),
                booking.getServiceType(),
                booking.getType(),
                booking.status(),
                booking.totalAmount(),
                booking.getCreatedAt(),
                booking.getOccurrences().stream().map(OccurrenceResponse::from).toList());
    }
}
