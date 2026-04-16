package com.dwp.interview.ticketservice;

import com.dwp.interview.ticketservice.domain.TicketTypeRequest;
import com.dwp.interview.ticketservice.domain.TicketTypeRequest.Type;
import com.dwp.interview.ticketservice.exception.InvalidPurchaseException;
import com.dwp.interview.thirdparty.paymentgateway.TicketPaymentService;
import com.dwp.interview.thirdparty.seatbooking.SeatReservationService;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class TicketServiceImpl implements TicketService {

    private static final int MAX_TICKETS_PER_PURCHASE = 25;
    private static final Map<Type, Integer> TICKET_PRICES = Map.of(
            Type.ADULT, 25,
            Type.CHILD, 15,
            Type.INFANT, 0
    );

    private final TicketPaymentService ticketPaymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(
            TicketPaymentService ticketPaymentService,
            SeatReservationService seatReservationService
    ) {
        this.ticketPaymentService = Objects.requireNonNull(ticketPaymentService, "ticketPaymentService must not be null");
        this.seatReservationService = Objects.requireNonNull(seatReservationService, "seatReservationService must not be null");
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) {
        validateAccountId(accountId);
        validateTicketRequests(ticketTypeRequests);

        Map<Type, Integer> ticketCounts = summariseRequests(ticketTypeRequests);
        validateBusinessRules(ticketCounts);

        int totalAmount = calculateTotalAmount(ticketCounts);
        int totalSeats = calculateTotalSeats(ticketCounts);

        ticketPaymentService.makePayment(accountId, totalAmount);
        seatReservationService.reserveSeat(accountId, totalSeats);
    }

    private void validateAccountId(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException("accountId must be greater than zero");
        }
    }

    private void validateTicketRequests(TicketTypeRequest[] ticketTypeRequests) {
        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException("At least one ticket request is required");
        }
        for (TicketTypeRequest ticketTypeRequest : ticketTypeRequests) {
            if (ticketTypeRequest == null) {
                throw new InvalidPurchaseException("ticketTypeRequests must not contain null entries");
            }
        }
    }

    private Map<Type, Integer> summariseRequests(TicketTypeRequest[] ticketTypeRequests) {
        Map<Type, Integer> counts = new EnumMap<>(Type.class);
        for (Type type : Type.values()) {
            counts.put(type, 0);
        }

        for (TicketTypeRequest request : ticketTypeRequests) {
            counts.merge(request.getTicketType(), request.getNoOfTickets(), Integer::sum);
        }
        return counts;
    }

    private void validateBusinessRules(Map<Type, Integer> ticketCounts) {
        int adultTickets = ticketCounts.get(Type.ADULT);
        int childTickets = ticketCounts.get(Type.CHILD);
        int infantTickets = ticketCounts.get(Type.INFANT);
        int totalTickets = adultTickets + childTickets + infantTickets;

        if (totalTickets == 0) {
            throw new InvalidPurchaseException("At least one ticket must be purchased");
        }
        if (totalTickets > MAX_TICKETS_PER_PURCHASE) {
            throw new InvalidPurchaseException("A maximum of 25 tickets can be purchased at a time");
        }
        if (adultTickets == 0 && (childTickets > 0 || infantTickets > 0)) {
            throw new InvalidPurchaseException("Child and infant tickets require at least one adult ticket");
        }
        if (infantTickets > adultTickets) {
            throw new InvalidPurchaseException("Each infant must be accompanied by an adult");
        }
    }

    private int calculateTotalAmount(Map<Type, Integer> ticketCounts) {
        return ticketCounts.entrySet().stream()
                .mapToInt(entry -> TICKET_PRICES.get(entry.getKey()) * entry.getValue())
                .sum();
    }

    private int calculateTotalSeats(Map<Type, Integer> ticketCounts) {
        return ticketCounts.get(Type.ADULT) + ticketCounts.get(Type.CHILD);
    }
}
