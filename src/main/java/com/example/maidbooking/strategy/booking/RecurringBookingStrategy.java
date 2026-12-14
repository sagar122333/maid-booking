package com.example.maidbooking.strategy.booking;

import com.example.maidbooking.config.BookingProperties;
import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.dto.request.RecurrenceRequest;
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
public class RecurringBookingStrategy implements BookingStrategy {

    private final Clock clock;
    private final BookingProperties properties;

    @Override
    public BookingType type() {
        return BookingType.RECURRING;
    }

    @Override
    public List<TimeSlot> resolveSlots(CreateBookingRequest request) {
        RecurrenceRequest recurrence = Optional.ofNullable(request.recurrence())
                .orElseThrow(() -> new InvalidRequestException("recurrence is required for recurring bookings"));
        requireWithinHorizon(recurrence);

        LocalDateTime now = LocalDateTime.now(clock);
        List<TimeSlot> upcoming = recurrence.slots(request.duration()).stream()
                .filter(slot -> slot.start().isAfter(now))
                .toList();
        if (upcoming.isEmpty()) {
            throw new InvalidRequestException("Recurrence produces no upcoming occurrences");
        }
        return upcoming;
    }

    private void requireWithinHorizon(RecurrenceRequest recurrence) {
        if (recurrence.spanInDays() > properties.recurrenceHorizonDays()) {
            throw new InvalidRequestException(
                    "Recurrence cannot span more than %d days".formatted(properties.recurrenceHorizonDays()));
        }
    }
}
