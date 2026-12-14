package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class MinRatingFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.ofNullable(request.minRating())
                .map(minRating -> (root, query, builder) ->
                        builder.greaterThanOrEqualTo(root.<Double>get("rating"), minRating));
    }
}
