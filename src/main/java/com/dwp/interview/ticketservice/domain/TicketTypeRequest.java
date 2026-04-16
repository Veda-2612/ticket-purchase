package com.dwp.interview.ticketservice.domain;

import java.util.Objects;

public final class TicketTypeRequest {

    private final Type type;
    private final int noOfTickets;

    public TicketTypeRequest(Type type, int noOfTickets) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        if (noOfTickets < 0) {
            throw new IllegalArgumentException("noOfTickets must not be negative");
        }
        this.noOfTickets = noOfTickets;
    }

    public Type getTicketType() {
        return type;
    }

    public int getNoOfTickets() {
        return noOfTickets;
    }

    public enum Type {
        INFANT,
        CHILD,
        ADULT
    }
}
