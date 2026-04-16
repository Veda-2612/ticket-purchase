package com.dwp.interview.ticketservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.dwp.interview.ticketservice.domain.TicketTypeRequest;
import com.dwp.interview.ticketservice.domain.TicketTypeRequest.Type;
import com.dwp.interview.ticketservice.exception.InvalidPurchaseException;
import com.dwp.interview.thirdparty.paymentgateway.TicketPaymentService;
import com.dwp.interview.thirdparty.seatbooking.SeatReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketServiceImplTest {

    private CapturingTicketPaymentService paymentService;
    private CapturingSeatReservationService reservationService;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        paymentService = new CapturingTicketPaymentService();
        reservationService = new CapturingSeatReservationService();
        ticketService = new TicketServiceImpl(paymentService, reservationService);
    }

    @Test
    void shouldCalculatePaymentAndSeatsForMixedPurchase() {
        ticketService.purchaseTickets(
                42L,
                new TicketTypeRequest(Type.ADULT, 2),
                new TicketTypeRequest(Type.CHILD, 3),
                new TicketTypeRequest(Type.INFANT, 1)
        );

        assertEquals(42L, paymentService.accountId);
        assertEquals(95, paymentService.totalAmountToPay);
        assertEquals(42L, reservationService.accountId);
        assertEquals(5, reservationService.totalSeatsToAllocate);
    }

    @Test
    void shouldReserveNoSeatForInfants() {
        ticketService.purchaseTickets(
                7L,
                new TicketTypeRequest(Type.ADULT, 1),
                new TicketTypeRequest(Type.INFANT, 1)
        );

        assertEquals(25, paymentService.totalAmountToPay);
        assertEquals(1, reservationService.totalSeatsToAllocate);
    }

    @Test
    void shouldRejectInvalidAccountId() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(0L, new TicketTypeRequest(Type.ADULT, 1))
        );
    }

    @Test
    void shouldRejectWhenNoTicketRequestsProvided() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L)
        );
    }

    @Test
    void shouldRejectChildOnlyPurchase() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L, new TicketTypeRequest(Type.CHILD, 1))
        );
    }

    @Test
    void shouldRejectInfantOnlyPurchase() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L, new TicketTypeRequest(Type.INFANT, 1))
        );
    }

    @Test
    void shouldRejectMoreThanTwentyFiveTickets() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(
                        1L,
                        new TicketTypeRequest(Type.ADULT, 20),
                        new TicketTypeRequest(Type.CHILD, 6)
                )
        );
    }

    @Test
    void shouldRejectMoreInfantsThanAdults() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(
                        1L,
                        new TicketTypeRequest(Type.ADULT, 1),
                        new TicketTypeRequest(Type.INFANT, 2)
                )
        );
    }

    @Test
    void shouldRejectZeroTotalTickets() {
        assertThrows(
                InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(
                        1L,
                        new TicketTypeRequest(Type.ADULT, 0),
                        new TicketTypeRequest(Type.CHILD, 0),
                        new TicketTypeRequest(Type.INFANT, 0)
                )
        );
    }

    private static final class CapturingTicketPaymentService extends TicketPaymentService {
        private Long accountId;
        private int totalAmountToPay;

        @Override
        public void makePayment(Long accountId, int totalAmountToPay) {
            this.accountId = accountId;
            this.totalAmountToPay = totalAmountToPay;
        }
    }

    private static final class CapturingSeatReservationService extends SeatReservationService {
        private Long accountId;
        private int totalSeatsToAllocate;

        @Override
        public void reserveSeat(Long accountId, int totalSeatsToAllocate) {
            this.accountId = accountId;
            this.totalSeatsToAllocate = totalSeatsToAllocate;
        }
    }
}
