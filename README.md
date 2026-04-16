# Ticket Service

This project implements a cinema `TicketService` that validates purchase requests, calculates payment totals, and reserves the correct number of seats.

## Business Rules Enforced

- Supported ticket types are `ADULT`, `CHILD`, and `INFANT`.
- Prices are `ADULT = £25`, `CHILD = £15`, `INFANT = £0`.
- A purchase can contain at most `25` tickets in total.
- `CHILD` and `INFANT` tickets require at least one `ADULT` ticket in the same purchase.
- `INFANT` tickets do not reserve seats.
- Each infant must be accompanied by an adult, so infant tickets cannot exceed adult tickets.
- Invalid account IDs (`null`, zero, or negative) are rejected.
- Empty purchase requests and zero-ticket purchases are rejected.

## Implementation Notes

- `TicketTypeRequest` is implemented as an immutable value object.
- `TicketServiceImpl` depends on the existing third-party services:
  - `TicketPaymentService`
  - `SeatReservationService`
- Seat reservations are made only for adult and child tickets.
- Payment requests include only the payable ticket types.

## Project Structure

- `src/main/java/com/dwp/interview/ticketservice/TicketService.java`
- `src/main/java/com/dwp/interview/ticketservice/TicketServiceImpl.java`
- `src/main/java/com/dwp/interview/ticketservice/domain/TicketTypeRequest.java`
- `src/main/java/com/dwp/interview/ticketservice/exception/InvalidPurchaseException.java`
- `src/main/java/com/dwp/interview/thirdparty/...`
- `src/test/java/com/dwp/interview/ticketservice/TicketServiceImplTest.java`

## Running Tests

Use the Maven wrapper:

```powershell
.\mvnw.cmd test
```

## Test Coverage

The test suite covers:

- Successful mixed-ticket purchases
- Seat allocation rules for infants
- Invalid account IDs
- Empty requests
- Child-only and infant-only purchases
- Purchases above the 25-ticket limit
- More infants than adults
- Requests with zero total tickets
