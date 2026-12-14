package com.example.maidbooking.dto.request;

import com.example.maidbooking.enums.Gender;
import com.example.maidbooking.enums.ServiceType;
import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.model.TimeSlot;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

public record MaidSearchRequest(String locality,
                                ServiceType serviceType,
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                @DecimalMin("0.0") @DecimalMax("5.0") Double minRating,
                                @Positive BigDecimal maxHourlyRate,
                                Gender gender,
                                Set<String> skills) {

    public MaidSearchRequest {
        skills = skills == null ? Set.of() : Set.copyOf(skills);
    }

    public Optional<TimeSlot> requestedSlot() {
        if (from == null && to == null) {
            return Optional.empty();
        }
        if (from == null || to == null) {
            throw new InvalidRequestException("Both 'from' and 'to' are required to filter by availability");
        }
        return Optional.of(new TimeSlot(from, to));
    }
}
