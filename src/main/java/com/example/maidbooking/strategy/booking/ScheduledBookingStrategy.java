package com.example.maidbooking.strategy.booking;

import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.model.TimeSlot;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduledBookingStrategy implements BookingStrategy {

    private final Clock clock;

    @Override
    public BookingType type() {
        return BookingType.SCHEDULED;
    }

    @Override
    public List<TimeSlot> resolveSlots(CreateBookingRequest request) {
        LocalDateTime start = Optional.ofNullable(request.startTime())
                .orElseThrow(() -> new InvalidRequestException("startTime is required for scheduled bookings"));
        if (!start.isAfter(LocalDateTime.now(clock))) {
            throw new InvalidRequestException("Scheduled bookings must start in the future");
        }
        return List.of(TimeSlot.of(start, request.duration()));
    }
}
