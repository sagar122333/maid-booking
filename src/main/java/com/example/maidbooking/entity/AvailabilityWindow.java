package com.example.maidbooking.entity;

import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.model.TimeSlot;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.DayOfWeek;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AvailabilityWindow {

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek day;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    public AvailabilityWindow(DayOfWeek day, LocalTime startTime, LocalTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new InvalidRequestException("Availability window end must be after its start");
        }
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean covers(TimeSlot slot) {
        return slot.date().getDayOfWeek() == day
                && !slot.start().toLocalTime().isBefore(startTime)
                && !slot.end().toLocalTime().isAfter(endTime);
    }
}
