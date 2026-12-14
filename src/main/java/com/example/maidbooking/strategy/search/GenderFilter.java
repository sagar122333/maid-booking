package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class GenderFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.ofNullable(request.gender())
                .map(gender -> (root, query, builder) -> builder.equal(root.get("gender"), gender));
    }
}
