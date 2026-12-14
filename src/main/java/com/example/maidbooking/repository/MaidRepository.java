package com.example.maidbooking.repository;

import com.example.maidbooking.entity.Maid;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaidRepository extends JpaRepository<Maid, Long>, JpaSpecificationExecutor<Maid> {

    @Override
    @EntityGraph(attributePaths = "availabilityWindows")
    List<Maid> findAll(Specification<Maid> specification);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Maid m where m.id = :id")
    Optional<Maid> findByIdForUpdate(@Param("id") Long id);
}
