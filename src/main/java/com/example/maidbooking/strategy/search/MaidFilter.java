package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;

public interface MaidFilter {

    Optional<Specification<Maid>> specificationFor(MaidSearchRequest request);
}
