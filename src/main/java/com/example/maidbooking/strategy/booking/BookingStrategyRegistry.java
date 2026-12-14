package com.example.maidbooking.strategy.booking;

import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.exception.InvalidRequestException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class BookingStrategyRegistry {

    private final Map<BookingType, BookingStrategy> strategies;

    public BookingStrategyRegistry(List<BookingStrategy> strategies) {
        this.strategies = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(BookingStrategy::type, Function.identity()));
    }

    public BookingStrategy get(BookingType type) {
        return Optional.ofNullable(strategies.get(type))
                .orElseThrow(() -> new InvalidRequestException("Unsupported booking type: " + type));
    }
}
