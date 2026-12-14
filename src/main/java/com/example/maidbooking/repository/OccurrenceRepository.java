package com.example.maidbooking.repository;

import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.enums.OccurrenceStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OccurrenceRepository extends JpaRepository<BookingOccurrence, Long> {

    @Query("""
            select count(o) from BookingOccurrence o
            where o.booking.maid.id = :maidId
              and o.status in :statuses
              and o.startTime < :end
              and o.endTime > :start
            """)
    long countOverlapping(@Param("maidId") Long maidId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("statuses") Collection<OccurrenceStatus> statuses);

    @Query("""
            select distinct o.booking.maid.id from BookingOccurrence o
            where o.booking.maid.id in :maidIds
              and o.status in :statuses
              and o.startTime < :end
              and o.endTime > :start
            """)
    List<Long> findBusyMaidIds(@Param("maidIds") Collection<Long> maidIds,
                               @Param("start") LocalDateTime start,
                               @Param("end") LocalDateTime end,
                               @Param("statuses") Collection<OccurrenceStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from BookingOccurrence o where o.status = :status and o.booking.createdAt < :cutoff")
    List<BookingOccurrence> findStaleForUpdate(@Param("status") OccurrenceStatus status,
                                               @Param("cutoff") LocalDateTime cutoff);
}
