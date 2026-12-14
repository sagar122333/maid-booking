package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.enums.ServiceType;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class ServiceTypeFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.ofNullable(request.serviceType())
                .map(type -> (root, query, builder) -> builder.isMember(type, root.<Set<ServiceType>>get("services")));
    }
}
