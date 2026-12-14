package com.example.maidbooking.dto.request;

import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.enums.Gender;
import com.example.maidbooking.enums.ServiceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record OnboardMaidRequest(@NotBlank String name,
                                 @NotBlank String locality,
                                 @NotNull Gender gender,
                                 @NotEmpty Set<ServiceType> services,
                                 Set<@NotBlank String> skills,
                                 @NotNull @Positive BigDecimal hourlyRate,
                                 @DecimalMin("0.0") @DecimalMax("5.0") Double rating,
                                 @NotEmpty List<@Valid @NotNull AvailabilityWindowRequest> availability) {

    public Maid toEntity() {
        return new Maid(
                name,
                locality,
                gender,
                services,
                skills == null ? Set.of() : skills,
                hourlyRate,
                Optional.ofNullable(rating).orElse(0.0),
                availability.stream().map(AvailabilityWindowRequest::toEntity).toList());
    }
}
