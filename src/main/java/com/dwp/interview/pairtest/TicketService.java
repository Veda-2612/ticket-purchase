package com.dwp.interview.pairtest;

import com.dwp.interview.pairtest.domain.TicketTypeRequest;

public interface TicketService {

    void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests);
}
