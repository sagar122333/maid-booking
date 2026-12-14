package com.example.maidbooking.scheduler;

import com.example.maidbooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {

    private final BookingService bookingService;

    @Scheduled(fixedDelayString = "${maid.booking.expiry-scan-interval:PT1M}")
    public void expireUnpaidOccurrences() {
        int expired = bookingService.expireUnpaidOccurrences();
        if (expired > 0) {
            log.info("Expired {} unpaid occurrences", expired);
        }
    }
}
