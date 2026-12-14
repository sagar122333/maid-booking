package com.example.maidbooking.dto.request;

import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.model.TimeSlot;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

public record RecurrenceRequest(@NotEmpty Set<DayOfWeek> daysOfWeek,
                                @NotNull LocalTime startTime,
                                @NotNull LocalDate from,
                                @NotNull LocalDate until) {

    public long spanInDays() {
        return ChronoUnit.DAYS.between(from, until) + 1;
    }

    public List<TimeSlot> slots(Duration duration) {
        if (until.isBefore(from)) {
            throw new InvalidRequestException("Recurrence 'until' must not be before 'from'");
        }
        return from.datesUntil(until.plusDays(1))
                .filter(date -> daysOfWeek.contains(date.getDayOfWeek()))
                .map(date -> TimeSlot.of(date.atTime(startTime), duration))
                .toList();
    }
}
