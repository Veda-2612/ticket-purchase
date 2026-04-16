package com.dwp.interview.ticketservice;

import com.dwp.interview.ticketservice.domain.TicketTypeRequest;

public interface TicketService {

    void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests);
}
