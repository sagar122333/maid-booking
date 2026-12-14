package com.example.maidbooking.strategy.search;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.entity.Maid;
import jakarta.persistence.criteria.Predicate;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class SkillsFilter implements MaidFilter {

    @Override
    public Optional<Specification<Maid>> specificationFor(MaidSearchRequest request) {
        return Optional.of(request.skills())
                .filter(skills -> !skills.isEmpty())
                .map(skills -> (root, query, builder) -> builder.and(skills.stream()
                        .map(skill -> builder.isMember(skill.trim().toLowerCase(Locale.ROOT), root.<Set<String>>get("skills")))
                        .toArray(Predicate[]::new)));
    }
}
