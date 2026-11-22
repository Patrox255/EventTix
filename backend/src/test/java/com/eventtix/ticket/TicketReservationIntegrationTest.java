package com.eventtix.ticket;

import com.eventtix.IntegrationTest;
import com.eventtix.event.entities.EventStatusEnum;
import com.eventtix.event.exceptions.EventStatusDoesNotAllowForNewTicketsException;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.entities.TicketStatusEnum;
import com.eventtix.ticket.exceptions.*;
import com.eventtix.user.entities.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Cart + reservation scenarios. Most tests run inside one rolled-back test transaction, however the concurrency tests
 * at the bottom are the exception - there it has to be commited to the database, therefore other threads can see the
 * changes.
 */
@IntegrationTest
public class TicketReservationIntegrationTest extends TicketingIntegrationTestBase {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private boolean committedToDatabase = false;

    @AfterEach
    void cleanCommittedData() {
        if (!committedToDatabase) {
            return;
        }

        // Because @AfterEach is executed inside the test transaction which is rolled back, we need to use flagForCommit.
        jdbcTemplate.execute("TRUNCATE TABLE ticket, event_section, event, event_information, organizer_member, "
                + "organizer, seat, seated_section, standing_section, location_section_subdivision, location, "
                + "\"user\" CASCADE");
        TestTransaction.flagForCommit();
    }

    // cart

    @Test
    void shouldAddSeatTicketToCartWithCurrentSectionPrice() {
        addSeatToCart(user1, seat(0));

        var cart = ticketService.getTicketsInUserCart(user1.getId());
        assertThat(cart).hasSize(1);
        assertThat(cart.getFirst().getStatus()).isEqualTo(TicketStatusEnum.IN_CART);

        var ticket = ticketsOf(user1, TicketStatusEnum.IN_CART).getFirst();
        assertThat(ticket.getPrice()).isEqualByComparingTo(SEAT_PRICE);
        assertThat(ticket.getReservedUntil()).isNull();
    }

    @Test
    void shouldRejectAddingSameSeatToCartTwiceBySameUser() {
        addSeatToCart(user1, seat(0));

        assertThatThrownBy(() -> addSeatToCart(user1, seat(0)))
                .isInstanceOf(UserAlreadyHaveSuchTicketInTheCart.class);
        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(1);
    }

    @Test
    void shouldAllowAddingMultipleStandingTicketsToCart() {
        addStandingToCart(user1, 2);

        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(2);
    }

    @Test
    void shouldRejectAddingTicketWithoutSeatAndStandingSection() {
        var req = new CreateTicketRequest();
        req.setEventId(event.getId());

        assertThatThrownBy(() -> ticketService.addTicketToCart(req, user1.getId()))
                .isInstanceOf(ProvideEitherStandingSectionOrSeatToTicketException.class);
    }

    @Test
    void shouldRejectAddingSeatNotBelongingToEvent() {
        var req = new CreateTicketRequest();
        req.setEventId(event.getId());
        req.setSeatId(999_999L);

        assertThatThrownBy(() -> ticketService.addTicketToCart(req, user1.getId()))
                .isInstanceOf(TicketRelatedEventSectionNotFoundException.class);
    }

    @Test
    void shouldRejectAddingTicketOfInactiveEventSection() {
        var fresh = eventRepository.findForTicketsManagementById(event.getId()).orElseThrow();
        fresh.getEventSections().stream()
                .filter(es -> es.getSeatedSection() != null)
                .forEach(es -> es.setActive(false));
        eventRepository.saveAndFlush(fresh);

        assertThatThrownBy(() -> addSeatToCart(user1, seat(0)))
                .isInstanceOf(TicketRelatedEventSectionInactiveException.class);
    }

    @Test
    void shouldRejectAddingTicketWhenEventIsNotActive() {
        var fresh = eventRepository.findById(event.getId()).orElseThrow();
        fresh.setEventStatus(eventService.getEventStatusEntity(EventStatusEnum.CANCELLED));
        eventRepository.saveAndFlush(fresh);

        assertThatThrownBy(() -> addSeatToCart(user1, seat(0)))
                .isInstanceOf(EventStatusDoesNotAllowForNewTicketsException.class);
    }

    @Test
    void shouldNotReserveAnythingWhenTicketsAreOnlyInCart() {
        addSeatToCart(user1, seat(0));
        addSeatToCart(user2, seat(0));

        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(1);
        // standing availability is not affected by the carts either
        addStandingToCart(user1, 2);
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
    }

    @Test
    void shouldRemoveInCartTicketFromCart() {
        addSeatToCart(user1, seat(0));
        var ticket = ticketsOf(user1, TicketStatusEnum.IN_CART).getFirst();

        ticketService.removeTicketFromCart(ticket.getId(), user1.getId());
        flushAndClear();

        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).isEmpty();
    }

    @Test
    void shouldNotRemoveTicketOfAnotherUserFromCart() {
        addSeatToCart(user1, seat(0));
        var ticket = ticketsOf(user1, TicketStatusEnum.IN_CART).getFirst();

        ticketService.removeTicketFromCart(ticket.getId(), user2.getId());
        flushAndClear();

        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(1);
    }

    @Test
    void shouldNotRemoveAlreadyReservedTicketFromCart() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        var ticket = ticketsOf(user1, TicketStatusEnum.NOT_PAID).getFirst();

        ticketService.removeTicketFromCart(ticket.getId(), user1.getId());
        flushAndClear();

        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(1);
    }

    // reservation

    @Test
    void shouldRejectReservationOfEmptyCart() {
        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user1.getId()))
                .isInstanceOf(CartEmptyException.class);
    }

    @Test
    void shouldMoveCartTicketsToNotPaidAndSetReservationDeadline() {
        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 2);

        var before = Instant.now();
        ticketService.startReservationOfUserCart(user1.getId());
        var after = Instant.now();

        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).isEmpty();
        var reserved = ticketsOf(user1, TicketStatusEnum.NOT_PAID);
        assertThat(reserved).hasSize(3);
        var duration = paymentProperties.getOrderAndTicketReservationDuration();
        assertThat(reserved).allSatisfy(t ->
                assertThat(t.getReservedUntil()).isBetween(before.plus(duration), after.plus(duration)));
    }

    // seated sections: handling of reserved and bought tickets
    @Test
    void shouldRejectAddingReservedSeatToCartByAnotherUser() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());

        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class);
        // other seats are still free
        addSeatToCart(user2, seat(1));
    }

    @Test
    void shouldLetOnlyFirstReservationWinWhenSeatIsInTwoCarts() {
        addSeatToCart(user1, seat(0));
        addSeatToCart(user2, seat(0));

        ticketService.startReservationOfUserCart(user1.getId());

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user2.getId()))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class);
        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).isEmpty();
    }

    @Test
    void shouldKeepPaidSeatUnavailableAfterReservationWindowPassed() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        markTicketPaid(ticketsOf(user1, TicketStatusEnum.NOT_PAID).getFirst());

        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(SeatAlreadySoldException.class);

        // the cleanup must never touch paid tickets
        ticketService.releaseExpiredReservations();
        flushAndClear();
        assertThat(ticketsOf(user1, TicketStatusEnum.PAID)).hasSize(1);
        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(SeatAlreadySoldException.class);
    }

    // availability drops for standing sections
    @Test
    void shouldDecreaseStandingAvailabilityAndRejectNewTicketsWhenSoldOut() {
        var user1TicketsCount = 2;
        var user2TicketsCount = STANDING_CAPACITY - user1TicketsCount;
        addStandingToCart(user1, user1TicketsCount);
        // carts do not affect availability
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);

        ticketService.startReservationOfUserCart(user1.getId());
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - user1TicketsCount);

        addStandingToCart(user2, user2TicketsCount);
        ticketService.startReservationOfUserCart(user2.getId());
        assertThat(standingAvailable()).isZero();
        assertThat(eventAvailable()).isEqualTo(STANDING_CAPACITY + SEATS_COUNT - (user1TicketsCount + user2TicketsCount));

        assertThatThrownBy(() -> addStandingToCart(user3, 1))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class)
                .hasMessageContaining("fully reserved");
    }

    @Test
    void shouldReserveNothingWhenCartExceedsRemainingStandingPlaces() {
        addStandingToCart(user1, STANDING_CAPACITY - 1);
        // 1 place left
        ticketService.startReservationOfUserCart(user1.getId());

        addStandingToCart(user2, 2);
        // adding to the cart was allowed however the reservation should fail because there is only 1 place left
        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user2.getId()))
                .isInstanceOf(NotEnoughTicketsAvailableInStandingSectionException.class);

        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(2);
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).isEmpty();
        assertThat(standingAvailable()).isEqualTo(1);
    }

    @Test
    void shouldKeepReducingStandingAvailabilityForPaidTickets() {
        addStandingToCart(user1, STANDING_CAPACITY - 1);
        ticketService.startReservationOfUserCart(user1.getId());
        ticketsOf(user1, TicketStatusEnum.NOT_PAID).forEach(this::markTicketPaid);

        assertThat(standingAvailable()).isEqualTo(1);
        ticketService.releaseExpiredReservations();
        flushAndClear();
        assertThat(standingAvailable()).isEqualTo(1);
    }

    // standing sections handling proper errors when no more tickets are available
    @Test
    void shouldRejectAddingStandingTicketWhenSectionIsSoldOut() {
        addStandingToCart(user1, STANDING_CAPACITY);
        ticketService.startReservationOfUserCart(user1.getId());
        ticketsOf(user1, TicketStatusEnum.NOT_PAID).forEach(this::markTicketPaid);

        assertThat(standingAvailable()).isZero();
        assertThatThrownBy(() -> addStandingToCart(user2, 1))
                .isInstanceOf(StandingSectionSoldOutException.class)
                .hasMessageContaining("sold out");
    }

    @Test
    void shouldRejectReservationFromCartWhenStandingSectionWasSoldOutInMeantime() {
        addStandingToCart(user1, STANDING_CAPACITY);
        addStandingToCart(user2, 1);

        ticketService.startReservationOfUserCart(user1.getId());
        ticketsOf(user1, TicketStatusEnum.NOT_PAID).forEach(this::markTicketPaid);

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user2.getId()))
                .isInstanceOf(StandingSectionSoldOutException.class)
                .hasMessageContaining("sold out");
        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).isEmpty();
    }

    @Test
    void shouldRejectReservationFromCartWhenStandingSectionWasFullyReservedInMeantime() {
        addStandingToCart(user1, STANDING_CAPACITY);
        addStandingToCart(user2, 1);

        ticketService.startReservationOfUserCart(user1.getId());

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user2.getId()))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class)
                .hasMessageContaining("fully reserved");
        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).isEmpty();
    }

    @Test
    void shouldTreatStandingSectionAsReservedNotSoldOutWhenMixOfPaidAndReservedFillsCapacity() {
        addStandingToCart(user1, STANDING_CAPACITY - 1);
        ticketService.startReservationOfUserCart(user1.getId());
        ticketsOf(user1, TicketStatusEnum.NOT_PAID).forEach(this::markTicketPaid);

        addStandingToCart(user2, 1);
        ticketService.startReservationOfUserCart(user2.getId());

        assertThat(standingAvailable()).isZero();
        // 1 ticket is still only reserved (not paid), so it's not permanently sold out yet
        assertThatThrownBy(() -> addStandingToCart(user3, 1))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class)
                .hasMessageContaining("fully reserved");
    }

    @Test
    void shouldRejectReservationFromCartWhenSeatWasSoldInMeantime() {
        addSeatToCart(user1, seat(0));
        addSeatToCart(user2, seat(0));

        ticketService.startReservationOfUserCart(user1.getId());
        markTicketPaid(ticketsOf(user1, TicketStatusEnum.NOT_PAID).getFirst());

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user2.getId()))
                .isInstanceOf(SeatAlreadySoldException.class)
                .hasMessageContaining("already been sold");
        assertThat(ticketsOf(user2, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).isEmpty();
    }

    // reservation expiration
    @Test
    void shouldFreeStandingPlacesImmediatelyAfterReservationExpired() {
        addStandingToCart(user1, 3);
        ticketService.startReservationOfUserCart(user1.getId());
        assertThat(standingAvailable()).isZero();

        expireReservationsOf(user1);

        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
        addStandingToCart(user2, 1);
        ticketService.startReservationOfUserCart(user2.getId());
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 1L);
    }

    @Test
    void shouldFreeSeatImmediatelyAfterReservationExpiredBeforeCleanup() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        assertThatThrownBy(() -> addSeatToCart(user2, seat(0)))
                .isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class);

        expireReservationsOf(user1);

        addSeatToCart(user2, seat(0));
        ticketService.startReservationOfUserCart(user2.getId());
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).hasSize(1);
    }

    @Test
    void shouldRemoveExpiredReservationsAndRequireAddingToCartAgain() {
        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 1);
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);

        int removed = ticketService.releaseExpiredReservations();
        flushAndClear();

        assertThat(removed).isGreaterThanOrEqualTo(2);
        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(ticketService.getTicketsInUserCart(user1.getId())).isEmpty();
        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user1.getId()))
                .isInstanceOf(CartEmptyException.class);

        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 1);
        ticketService.startReservationOfUserCart(user1.getId());
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).hasSize(2);
    }

    @Test
    void shouldNotRemoveActiveReservationsNorPaidTickets() {
        // expired reservation
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);

        // active reservation
        addSeatToCart(user2, seat(1));
        ticketService.startReservationOfUserCart(user2.getId());

        // paid ticket
        addSeatToCart(user3, seat(2));
        ticketService.startReservationOfUserCart(user3.getId());
        markTicketPaid(ticketsOf(user3, TicketStatusEnum.NOT_PAID).getFirst());

        ticketService.releaseExpiredReservations();
        flushAndClear();

        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).hasSize(1);
        assertThat(ticketsOf(user3, TicketStatusEnum.PAID)).hasSize(1);
    }

    @Test
    void shouldNotRemoveTicketsThatAreOnlyInTheCart() {
        addSeatToCart(user1, seat(0));
        addStandingToCart(user1, 1);

        int removed = ticketService.releaseExpiredReservations();
        flushAndClear();

        assertThat(removed).isZero();
        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(2);
    }

    @Test
    void shouldNotRestoreExpiredTicketToCartAfterSomeoneElseTookTheSeat() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);
        ticketService.releaseExpiredReservations();
        flushAndClear();

        // somebody else grabs the seat in the meantime
        addSeatToCart(user2, seat(0));
        ticketService.startReservationOfUserCart(user2.getId());

        // the original owner has nothing left in the cart, so there is nothing to fight over
        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user1.getId()))
                .isInstanceOf(CartEmptyException.class);
        assertThat(allTicketsOf(user1)).isEmpty();
        assertThat(ticketsOf(user2, TicketStatusEnum.NOT_PAID)).hasSize(1);
    }

    @Test
    void shouldRejectCartWithMoreStandingTicketsThanSectionCapacity() {
        addStandingToCart(user1, STANDING_CAPACITY + 2);
        assertThat(ticketService.getTicketsInUserCart(user1.getId())).hasSize(STANDING_CAPACITY + 2);

        assertThatThrownBy(() -> ticketService.startReservationOfUserCart(user1.getId()))
                .isInstanceOf(NotEnoughTicketsAvailableInStandingSectionException.class)
                .hasMessageContaining(String.format("Available: %d, Desired: %d", STANDING_CAPACITY, STANDING_CAPACITY + 2));
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).isEmpty();
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY);
    }

    // the expired NOT_PAID ticket is still in the DB (cleanup has not run yet)
    // when the same user adds the same seat again. It must end up with exactly one ticket after the cleanup.
    @Test
    void shouldAllowAddingSameSeatAgainBeforeCleanupAndKeepOnlyTheNewTicket() {
        addSeatToCart(user1, seat(0));
        ticketService.startReservationOfUserCart(user1.getId());
        expireReservationsOf(user1);

        addSeatToCart(user1, seat(0));

        ticketService.releaseExpiredReservations();
        flushAndClear();

        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID)).isEmpty();
        assertThat(ticketsOf(user1, TicketStatusEnum.IN_CART)).hasSize(1);
        assertThat(allTicketsOf(user1)).hasSize(1);
    }

    // concurrency booking tests
    @Test
    void shouldPreventDoubleBookingOfSameSeatConcurrently() throws Exception {
        addSeatToCart(user1, seat(0));
        addSeatToCart(user2, seat(0));
        commitFixtureData();

        var results = startReservationsConcurrently(user1, user2);

        long succeeded = results.stream().filter(r -> r == null).count();
        assertThat(succeeded).as("only one user may reserve the seat").isEqualTo(1);
        assertThat(results.stream().filter(r -> r != null))
                .allSatisfy(r -> assertThat(r).isInstanceOf(ReservationHasBeenMadeBySomeoneElseException.class));
        assertThat(ticketsOf(user1, TicketStatusEnum.NOT_PAID).size()
                + ticketsOf(user2, TicketStatusEnum.NOT_PAID).size()).isEqualTo(1);
    }

    @Test
    void shouldNotOversellStandingSectionConcurrently() throws Exception {
        // capacity 3, both users want 2 -> only one of the carts fits
        addStandingToCart(user1, 2);
        addStandingToCart(user2, 2);
        commitFixtureData();

        var results = startReservationsConcurrently(user1, user2);

        assertThat(results.stream().filter(r -> r == null).count()).isEqualTo(1);
        assertThat(results.stream().filter(r -> r != null))
                .allSatisfy(r -> assertThat(r).isInstanceOf(NotEnoughTicketsAvailableInStandingSectionException.class));
        assertThat(standingAvailable()).isEqualTo(STANDING_CAPACITY - 2L);
    }

    /**
     * Commits the fixture created in baseSetUp (and the carts) so that other threads can see it.
     */
    private void commitFixtureData() {
        committedToDatabase = true;
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }

    /**
     * Starts the reservation for all the given users at the very same moment, each in its own thread (= own transaction).
     *
     * @return per user: null when the reservation succeeded, otherwise the thrown exception
     */
    private List<Throwable> startReservationsConcurrently(User... users) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(users.length);
        CountDownLatch ready = new CountDownLatch(users.length);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Throwable>> futures = new ArrayList<>();
        try {
            for (User user : users) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    go.await();
                    try {
                        ticketService.startReservationOfUserCart(user.getId());
                        return null;
                    } catch (Throwable t) {
                        return t;
                    }
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            go.countDown();

            List<Throwable> results = new ArrayList<>();
            for (var future : futures) {
                results.add(future.get(10, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }
}
