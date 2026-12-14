package com.example.maidbooking.dto.response;

import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.enums.Gender;
import com.example.maidbooking.enums.ServiceType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record MaidResponse(Long id,
                           String name,
                           String locality,
                           Gender gender,
                           Set<ServiceType> services,
                           Set<String> skills,
                           BigDecimal hourlyRate,
                           double rating,
                           List<AvailabilityWindowResponse> availability) {

    public static MaidResponse from(Maid maid) {
        return new MaidResponse(
                maid.getId(),
                maid.getName(),
                maid.getLocality(),
                maid.getGender(),
                Set.copyOf(maid.getServices()),
                Set.copyOf(maid.getSkills()),
                maid.getHourlyRate(),
                maid.getRating(),
                maid.getAvailabilityWindows().stream().map(AvailabilityWindowResponse::from).toList());
    }
}
