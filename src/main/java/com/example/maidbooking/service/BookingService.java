package com.example.maidbooking.service;

import com.example.maidbooking.config.BookingProperties;
import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.dto.response.BookingResponse;
import com.example.maidbooking.entity.Booking;
import com.example.maidbooking.entity.BookingOccurrence;
import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.exception.ResourceNotFoundException;
import com.example.maidbooking.model.TimeSlot;
import com.example.maidbooking.repository.BookingRepository;
import com.example.maidbooking.repository.OccurrenceRepository;
import com.example.maidbooking.strategy.booking.BookingStrategyRegistry;
import com.example.maidbooking.strategy.pricing.PricingStrategy;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final MaidService maidService;
    private final AvailabilityService availabilityService;
    private final BookingStrategyRegistry strategies;
    private final PricingStrategy pricingStrategy;
    private final BookingRepository bookingRepository;
    private final OccurrenceRepository occurrenceRepository;
    private final BookingProperties properties;
    private final Clock clock;

    @Transactional
    public BookingResponse book(CreateBookingRequest request) {
        Maid maid = maidService.lockMaid(request.maidId());
        requireServiceOffered(maid, request);

        List<TimeSlot> slots = strategies.get(request.type()).resolveSlots(request);
        availabilityService.requireAvailable(maid, slots);

        Booking booking = new Booking(
                request.customerId(), maid, request.serviceType(), request.type(), LocalDateTime.now(clock));
        slots.forEach(slot -> booking.addOccurrence(new BookingOccurrence(slot, pricingStrategy.priceFor(maid, slot))));
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        return BookingResponse.from(bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id)));
    }

    @Transactional
    public Booking lockBooking(Long id) {
        return bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    @Transactional
    public int expireUnpaidOccurrences() {
        LocalDateTime cutoff = LocalDateTime.now(clock).minus(properties.paymentHold());
        List<BookingOccurrence> stale = occurrenceRepository.findStaleForUpdate(OccurrenceStatus.PENDING_PAYMENT, cutoff);
        stale.forEach(BookingOccurrence::expire);
        return stale.size();
    }

    private void requireServiceOffered(Maid maid, CreateBookingRequest request) {
        if (!maid.offers(request.serviceType())) {
            throw new InvalidRequestException("Maid %s does not offer %s".formatted(maid.getName(), request.serviceType()));
        }
    }
}
