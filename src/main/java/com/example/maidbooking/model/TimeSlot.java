package com.example.maidbooking.model;

import com.example.maidbooking.exception.InvalidRequestException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TimeSlot(LocalDateTime start, LocalDateTime end) {

    public TimeSlot {
        if (!end.isAfter(start)) {
            throw new InvalidRequestException("Slot end must be after its start");
        }
        if (!end.toLocalDate().equals(start.toLocalDate())) {
            throw new InvalidRequestException("Slot must not span multiple days");
        }
    }

    public static TimeSlot of(LocalDateTime start, Duration duration) {
        return new TimeSlot(start, start.plus(duration));
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    public LocalDate date() {
        return start.toLocalDate();
    }
}
