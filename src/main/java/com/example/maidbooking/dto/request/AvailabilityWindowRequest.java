package com.example.maidbooking.dto.request;

import com.example.maidbooking.entity.AvailabilityWindow;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityWindowRequest(@NotNull DayOfWeek day,
                                        @NotNull LocalTime start,
                                        @NotNull LocalTime end) {

    public AvailabilityWindow toEntity() {
        return new AvailabilityWindow(day, start, end);
    }
}
