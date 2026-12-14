package com.example.maidbooking.service;

import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.exception.SlotUnavailableException;
import com.example.maidbooking.model.TimeSlot;
import com.example.maidbooking.repository.OccurrenceRepository;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final OccurrenceRepository occurrenceRepository;

    @Transactional(readOnly = true)
    public List<Maid> filterAvailable(List<Maid> maids, TimeSlot slot) {
        List<Maid> working = maids.stream().filter(maid -> maid.isWorkingDuring(slot)).toList();
        if (working.isEmpty()) {
            return List.of();
        }
        Set<Long> busy = Set.copyOf(occurrenceRepository.findBusyMaidIds(
                working.stream().map(Maid::getId).toList(),
                slot.start(),
                slot.end(),
                OccurrenceStatus.slotHolding()));
        return working.stream().filter(maid -> !busy.contains(maid.getId())).toList();
    }

    @Transactional(readOnly = true)
    public void requireAvailable(Maid maid, List<TimeSlot> slots) {
        slots.forEach(slot -> requireAvailable(maid, slot));
    }

    private void requireAvailable(Maid maid, TimeSlot slot) {
        if (!maid.isWorkingDuring(slot)) {
            throw new SlotUnavailableException("Maid %s does not work during %s - %s".formatted(maid.getName(), slot.start(), slot.end()));
        }
        long clashes = occurrenceRepository.countOverlapping(
                maid.getId(), slot.start(), slot.end(), OccurrenceStatus.slotHolding());
        if (clashes > 0) {
            throw new SlotUnavailableException("Maid %s is already booked during %s - %s".formatted(maid.getName(), slot.start(), slot.end()));
        }
    }
}
