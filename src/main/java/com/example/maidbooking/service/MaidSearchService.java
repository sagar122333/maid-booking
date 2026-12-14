package com.example.maidbooking.service;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.dto.response.MaidResponse;
import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.repository.MaidRepository;
import com.example.maidbooking.strategy.search.MaidFilter;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaidSearchService {

    private final MaidRepository maidRepository;
    private final AvailabilityService availabilityService;
    private final List<MaidFilter> filters;

    @Transactional(readOnly = true)
    public List<MaidResponse> search(MaidSearchRequest request) {
        List<Maid> candidates = maidRepository.findAll(specificationFor(request));
        List<Maid> matches = request.requestedSlot()
                .map(slot -> availabilityService.filterAvailable(candidates, slot))
                .orElse(candidates);

        return matches.stream()
                .sorted(Comparator.comparingDouble(Maid::getRating).reversed())
                .map(MaidResponse::from)
                .toList();
    }

    private Specification<Maid> specificationFor(MaidSearchRequest request) {
        return filters.stream()
                .flatMap(filter -> filter.specificationFor(request).stream())
                .reduce(Specification::and)
                .orElse((root, query, builder) -> builder.conjunction());
    }
}
