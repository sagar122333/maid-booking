package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class MaxHourlyRateFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.ofNullable(request.maxHourlyRate())
                .map(maxRate -> (root, query, builder) ->
                        builder.lessThanOrEqualTo(root.<BigDecimal>get("hourlyRate"), maxRate));
    }
}
