package com.example.maidbooking.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.maidbooking.config.BookingProperties;
import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.dto.request.RecurrenceRequest;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.enums.ServiceType;
import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.model.TimeSlot;
import com.example.maidbooking.strategy.booking.RecurringBookingStrategy;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RecurringBookingStrategyTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-10T04:30:00Z"), ZoneId.of("Asia/Kolkata"));
    private static final Set<DayOfWeek> WEEKDAYS = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);

    private final RecurringBookingStrategy strategy = new RecurringBookingStrategy(CLOCK, new BookingProperties(Duration.ofMinutes(15), 365));

    @Test
    void generatesOneSlotPerMatchingDay() {
        List<TimeSlot> slots = strategy.resolveSlots(request(recurrence(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20), WEEKDAYS)));

        assertThat(slots).hasSize(5);
        assertThat(slots).allMatch(slot -> slot.duration().equals(Duration.ofHours(1)));
    }

    @Test
    void dropsOccurrencesThatAlreadyStarted() {
        List<TimeSlot> slots = strategy.resolveSlots(request(recurrence(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), WEEKDAYS)));

        assertThat(slots).hasSize(1);
        assertThat(slots.get(0).date()).isEqualTo(LocalDate.of(2026, 12, 11));
    }

    @Test
    void rejectsRecurrenceBeyondTheHorizon() {
        CreateBookingRequest request = request(recurrence(LocalDate.of(2026, 12, 14), LocalDate.of(2028, 12, 14), WEEKDAYS));

        assertThatThrownBy(() -> strategy.resolveSlots(request)).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void rejectsMissingRecurrence() {
        assertThatThrownBy(() -> strategy.resolveSlots(request(null))).isInstanceOf(InvalidRequestException.class);
    }

    private RecurrenceRequest recurrence(LocalDate from, LocalDate until, Set<DayOfWeek> days) {
        return new RecurrenceRequest(days, LocalTime.of(9, 0), from, until);
    }

    private CreateBookingRequest request(RecurrenceRequest recurrence) {
        return new CreateBookingRequest(1L, 1L, ServiceType.CLEANING, BookingType.RECURRING, null, 60, recurrence);
    }
}
