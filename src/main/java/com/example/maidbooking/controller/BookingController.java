package com.example.maidbooking.controller;

import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.dto.response.BookingResponse;
import com.example.maidbooking.service.BookingService;
import com.example.maidbooking.service.CancellationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final CancellationService cancellationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.book(request);
    }

    @GetMapping("/{bookingId}")
    public BookingResponse get(@PathVariable Long bookingId) {
        return bookingService.get(bookingId);
    }

    @DeleteMapping("/{bookingId}")
    public BookingResponse cancelSeries(@PathVariable Long bookingId) {
        return cancellationService.cancelSeries(bookingId);
    }

    @DeleteMapping("/{bookingId}/occurrences/{occurrenceId}")
    public BookingResponse cancelOccurrence(@PathVariable Long bookingId, @PathVariable Long occurrenceId) {
        return cancellationService.cancelOccurrence(bookingId, occurrenceId);
    }
}
