package com.example.maidbooking.dto.response;

import com.example.maidbooking.entity.AvailabilityWindow;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityWindowResponse(DayOfWeek day, LocalTime start, LocalTime end) {

    public static AvailabilityWindowResponse from(AvailabilityWindow window) {
        return new AvailabilityWindowResponse(window.getDay(), window.getStartTime(), window.getEndTime());
    }
}
