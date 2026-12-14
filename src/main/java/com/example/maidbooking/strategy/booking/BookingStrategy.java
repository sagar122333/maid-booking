package com.example.maidbooking.strategy.booking;

import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.model.TimeSlot;
import java.util.List;

public interface BookingStrategy {

    BookingType type();

    List<TimeSlot> resolveSlots(CreateBookingRequest request);
}
