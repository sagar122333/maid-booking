package com.example.maidbooking.dto.request;

import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.enums.ServiceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.LocalDateTime;

public record CreateBookingRequest(@NotNull Long customerId,
                                   @NotNull Long maidId,
                                   @NotNull ServiceType serviceType,
                                   @NotNull BookingType type,
                                   LocalDateTime startTime,
                                   @NotNull @Min(30) @Max(480) Integer durationMinutes,
                                   @Valid RecurrenceRequest recurrence) {

    public Duration duration() {
        return Duration.ofMinutes(durationMinutes);
    }
}
