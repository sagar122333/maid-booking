package com.example.maidbooking.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.maidbooking.dto.request.AvailabilityWindowRequest;
import com.example.maidbooking.dto.request.CreateBookingRequest;
import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.dto.request.OnboardMaidRequest;
import com.example.maidbooking.dto.request.PaymentRequest;
import com.example.maidbooking.dto.request.RecurrenceRequest;
import com.example.maidbooking.dto.response.BookingResponse;
import com.example.maidbooking.dto.response.MaidResponse;
import com.example.maidbooking.dto.response.PaymentResponse;
import com.example.maidbooking.enums.BookingStatus;
import com.example.maidbooking.enums.BookingType;
import com.example.maidbooking.enums.Gender;
import com.example.maidbooking.enums.OccurrenceStatus;
import com.example.maidbooking.enums.PaymentMethod;
import com.example.maidbooking.enums.PaymentStatus;
import com.example.maidbooking.enums.ServiceType;
import com.example.maidbooking.exception.InvalidRequestException;
import com.example.maidbooking.exception.InvalidStateTransitionException;
import com.example.maidbooking.exception.SlotUnavailableException;
import com.example.maidbooking.service.BookingService;
import com.example.maidbooking.service.CancellationService;
import com.example.maidbooking.service.MaidSearchService;
import com.example.maidbooking.service.MaidService;
import com.example.maidbooking.service.PaymentService;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MaidBookingFlowIntegrationTest {

    private static final Long CUSTOMER_ID = 1L;

    @Autowired
    private MaidService maidService;
    @Autowired
    private MaidSearchService searchService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private CancellationService cancellationService;

    private final LocalDate baseDay = LocalDate.now().plusDays(10);

    private String locality;
    private MaidResponse maid;

    @BeforeEach
    void onboardMaid() {
        locality = "locality-" + UUID.randomUUID();
        List<AvailabilityWindowRequest> everyDay = EnumSet.allOf(DayOfWeek.class).stream()
                .map(day -> new AvailabilityWindowRequest(day, LocalTime.of(8, 0), LocalTime.of(18, 0)))
                .toList();
        maid = maidService.onboard(new OnboardMaidRequest(
                "Lakshmi",
                locality,
                Gender.FEMALE,
                Set.of(ServiceType.CLEANING, ServiceType.COOKING),
                Set.of("Deep-Clean"),
                new BigDecimal("300"),
                4.5,
                everyDay));
    }

    @Test
    void overlappingBookingIsRejected() {
        bookingService.book(scheduled(baseDay.atTime(9, 0), 2));

        assertThatThrownBy(() -> bookingService.book(scheduled(baseDay.atTime(10, 0), 2)))
                .isInstanceOf(SlotUnavailableException.class);
    }

    @Test
    void backToBackBookingIsAllowed() {
        bookingService.book(scheduled(baseDay.atTime(9, 0), 2));

        BookingResponse adjacent = bookingService.book(scheduled(baseDay.atTime(11, 0), 1));

        assertThat(adjacent.status()).isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void bookingOutsideWorkingHoursIsRejected() {
        assertThatThrownBy(() -> bookingService.book(scheduled(baseDay.atTime(6, 0), 1)))
                .isInstanceOf(SlotUnavailableException.class);
    }

    @Test
    void serviceNotOfferedIsRejected() {
        CreateBookingRequest laundry = new CreateBookingRequest(
                CUSTOMER_ID, maid.id(), ServiceType.LAUNDRY, BookingType.SCHEDULED, baseDay.atTime(9, 0), 60, null);

        assertThatThrownBy(() -> bookingService.book(laundry)).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void scheduledBookingIsPricedByDuration() {
        BookingResponse booking = bookingService.book(scheduled(baseDay.atTime(9, 0), 2));

        assertThat(booking.totalAmount()).isEqualByComparingTo("600");
    }

    @Test
    void recurringBookingCreatesOneOccurrencePerDay() {
        BookingResponse booking = bookingService.book(recurring(baseDay, baseDay.plusDays(6)));

        assertThat(booking.occurrences()).hasSize(7);
        assertThat(booking.totalAmount()).isEqualByComparingTo("2100");
    }

    @Test
    void recurringBookingIsAllOrNothingWhenOneOccurrenceConflicts() {
        bookingService.book(scheduled(baseDay.plusDays(2).atTime(9, 0), 1));

        assertThatThrownBy(() -> bookingService.book(recurring(baseDay, baseDay.plusDays(4))))
                .isInstanceOf(SlotUnavailableException.class);

        assertThat(bookingService.book(scheduled(baseDay.atTime(9, 0), 1)).status())
                .isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void payingConfirmsTheBooking() {
        BookingResponse booking = bookingService.book(scheduled(baseDay.atTime(9, 0), 1));

        List<PaymentResponse> payments = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.UPI, null), null);

        assertThat(payments).hasSize(1);
        assertThat(payments.get(0).status()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(bookingService.get(booking.id()).status()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void payingTwiceIsRejected() {
        BookingResponse booking = bookingService.book(scheduled(baseDay.atTime(9, 0), 1));
        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD, null), null);

        assertThatThrownBy(() -> paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD, null), null))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void replayedIdempotencyKeyReturnsTheOriginalPayments() {
        BookingResponse booking = bookingService.book(scheduled(baseDay.atTime(9, 0), 1));

        List<PaymentResponse> first = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.WALLET, null), "key-1");
        List<PaymentResponse> replay = paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.WALLET, null), "key-1");

        assertThat(replay).extracting(PaymentResponse::id).containsExactlyElementsOf(first.stream().map(PaymentResponse::id).toList());
    }

    @Test
    void recurringOccurrencesCanBePaidIndividually() {
        BookingResponse booking = bookingService.book(recurring(baseDay, baseDay.plusDays(2)));
        Long firstOccurrence = booking.occurrences().get(0).id();

        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD, Set.of(firstOccurrence)), null);

        BookingResponse updated = bookingService.get(booking.id());
        assertThat(updated.occurrences().get(0).status()).isEqualTo(OccurrenceStatus.CONFIRMED);
        assertThat(updated.occurrences().get(1).status()).isEqualTo(OccurrenceStatus.PENDING_PAYMENT);
        assertThat(updated.status()).isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void cancellingOneOccurrenceRefundsItAndFreesItsSlot() {
        BookingResponse booking = bookingService.book(recurring(baseDay, baseDay.plusDays(2)));
        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD, null), null);
        Long firstOccurrence = booking.occurrences().get(0).id();

        BookingResponse updated = cancellationService.cancelOccurrence(booking.id(), firstOccurrence);

        assertThat(updated.occurrences().get(0).status()).isEqualTo(OccurrenceStatus.CANCELLED);
        assertThat(updated.occurrences().get(0).refundedAmount()).isEqualByComparingTo("300");
        assertThat(updated.occurrences().get(1).status()).isEqualTo(OccurrenceStatus.CONFIRMED);
        assertThat(bookingService.book(scheduled(baseDay.atTime(9, 0), 1)).status()).isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void cancellingTheSeriesCancelsEveryOccurrence() {
        BookingResponse booking = bookingService.book(recurring(baseDay, baseDay.plusDays(2)));
        paymentService.pay(booking.id(), new PaymentRequest(PaymentMethod.CARD, null), null);

        BookingResponse cancelled = cancellationService.cancelSeries(booking.id());

        assertThat(cancelled.status()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelled.occurrences()).allMatch(occurrence -> occurrence.refundedAmount().compareTo(new BigDecimal("300")) == 0);
        assertThatThrownBy(() -> cancellationService.cancelSeries(booking.id()))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void searchReturnsOnlyMaidsFreeForTheRequestedTime() {
        MaidSearchRequest request = searchRequest(null, null);
        assertThat(searchService.search(request)).hasSize(1);

        bookingService.book(scheduled(baseDay.atTime(9, 0), 2));

        assertThat(searchService.search(request)).isEmpty();
    }

    @Test
    void searchAppliesFilters() {
        assertThat(searchService.search(searchRequest(4.8, null))).isEmpty();
        assertThat(searchService.search(searchRequest(null, ServiceType.LAUNDRY))).isEmpty();
        assertThat(searchService.search(new MaidSearchRequest(
                locality.toUpperCase(), ServiceType.CLEANING, null, null, 4.0, new BigDecimal("400"), Gender.FEMALE, Set.of("deep-clean"))))
                .hasSize(1);
    }

    @Test
    void concurrentBookingsOfTheSameSlotYieldASingleWinner() throws Exception {
        int contenders = 8;
        ExecutorService pool = Executors.newFixedThreadPool(contenders);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Boolean>> outcomes = new ArrayList<>();

        for (int i = 0; i < contenders; i++) {
            outcomes.add(pool.submit(() -> {
                startGate.await();
                try {
                    bookingService.book(scheduled(baseDay.atTime(9, 0), 1));
                    return true;
                } catch (SlotUnavailableException e) {
                    return false;
                }
            }));
        }
        startGate.countDown();

        long winners = 0;
        for (Future<Boolean> outcome : outcomes) {
            if (outcome.get()) {
                winners++;
            }
        }
        pool.shutdown();

        assertThat(winners).isEqualTo(1);
    }

    private CreateBookingRequest scheduled(LocalDateTime start, int hours) {
        return new CreateBookingRequest(
                CUSTOMER_ID, maid.id(), ServiceType.CLEANING, BookingType.SCHEDULED, start, hours * 60, null);
    }

    private CreateBookingRequest recurring(LocalDate from, LocalDate until) {
        return new CreateBookingRequest(
                CUSTOMER_ID,
                maid.id(),
                ServiceType.CLEANING,
                BookingType.RECURRING,
                null,
                60,
                new RecurrenceRequest(EnumSet.allOf(DayOfWeek.class), LocalTime.of(9, 0), from, until));
    }

    private MaidSearchRequest searchRequest(Double minRating, ServiceType serviceType) {
        return new MaidSearchRequest(
                locality, serviceType, baseDay.atTime(9, 0), baseDay.atTime(10, 0), minRating, null, null, null);
    }
}
