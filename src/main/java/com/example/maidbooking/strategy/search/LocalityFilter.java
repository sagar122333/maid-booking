package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class LocalityFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.ofNullable(request.locality())
                .map(locality -> (root, query, builder) ->
                        builder.equal(builder.lower(root.<String>get("locality")), locality.toLowerCase(Locale.ROOT)));
    }
}
