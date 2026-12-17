---
tags: [api-contract, pms, kafka, payment, milestone-1]
aliases: [PMS Contract Payment, PMS payment operations, OWNER_COLLECTED payment flow]
status: proposed
created: 2026-12-15
---
# PMS contract, part 4: payment (draft 0.1)

> [!abstract] Summary
> The payment part of the PMS contract. Every booking through the PMS is `OWNER_COLLECTED`: the owner of the room sells the room, collects the money on its own payment page, and refunds it. The requesting Customer Portal captures nothing and refunds nothing. This part adds to the quote the payment link and the cancellation policy, replaces the captured payment of a create with a payment session that the owner verifies itself, defines how the owner recovers a payment that has no booking, adds the topic `pms.reservation.payment.outcome` for refund results, moves the cancellation decision to the owner, and lists the return addresses and payment domains. It replaces the earlier flow in which the requester captured and refunded (part 2, section 3, and part 3, section 8, as written before this part). The rules are written in terms of results (paid, refunded, session expired), not the events of one gateway: the Provider Portal of Squad 9 uses PayPal, and those of Squad 10 and Squad 4 use Stripe. Team 17 wrote the decisions; Squad 4 writes the wording for its own side. Every point is **Proposed by Squad 9** until Squad 10 and Squad 4 confirm it.

**Điều hướng:** ⬆ [[technical-documents/pms-contract/00-index|PMS Contract]] · [[technical-documents/pms-contract/02-booking-operations|Part 2, booking]] · [[technical-documents/pms-contract/03-provider-portal-operations|Part 3, Provider Portals]] · [[design-rationales/01-pms-plan|PMS Plan]] · [[AGENTS|Project Rules]]

## 1. Scope and sources

| Item | Value |
|---|---|
| Part | Payment of a booking of the other squad's room: quote, create, refund of an unused payment, refund outcome, cancellation, return addresses |
| Written by | Squad 9, Team 17 (Booking Relay, PM3). Squad 4 wrote the wording of the quote request, the cancellation answer and the refund outcome for its own Provider Portal (delivered 15/12/2026, part 3, section 16) |
| Operations changed | PMS-API-06 and PMS-API-12 (quote), PMS-API-07 and PMS-API-13 (create), PMS-API-08 and PMS-API-14 (cancel), PMS-API-09 (outcome), PMS-API-15 (the refund of a cancellation by the receptionist). New topic `pms.reservation.payment.outcome` |
| Level | Ultimo, Kafka only (BE-U09) |
| Status | Proposed by Squad 9 on 2026-12-15. PR #14 (merged 2026-12-15) already removed `PARTNER_COLLECTED` and the `DUE` settlement. When this part is merged, its text wins over the earlier payment text of parts 2 and 3 and of the PMS plan |
| Not in this part | Rating between the two Customer Portals and the Provider Portals (part 3, section 11), which is settled separately |

| Source | Text |
|---|---|
| Message 16 (13 December 2026, Team 17 to Team 18) | Every booking through the PMS is `OWNER_COLLECTED`, and the Provider Portal closes the payment link when a quote expires |
| Message 20 (13 December 2026, Team 18 to Team 17) | Team 18 agrees to both decisions, confirms four points, and proposes ten points for the payment part |
| Message 24 (14 December 2026, Team 17 to Team 18) | Team 17 accepts the ten points (five changes of wording), a new `orderId` for every quote with `replacesOrderId`, and the deadline of 27/12/2026 |
| Message 28 (14 December 2026, Team 18 to Team 17) | Team 18 accepts message 24, `requestedAt` for cancellation, `FUNDS_UPDATED` with `OWNER_REFUND`, `CANCELLATION_REFUSED`, the shared table of return addresses, and closing PR #13 when this part is merged |

## 2. Principles

| # | Rule |
|---|---|
| P1 | Every booking through the PMS is `OWNER_COLLECTED`. `payment.mode` has one value. A requester never captures, holds or refunds the money of a room of the other squad |
| P2 | The customer pays on a payment page of the owner. The requester only sends the customer there and sends the create when the customer returns through `successUrl`, or from a job when the customer does not return (section 4) |
| P3 | The owner never trusts the return of the customer. It asks its payment gateway whether the session was paid (section 4) |
| P4 | A payment that has no booking is refunded in full by the owner (section 5) |
| P5 | The contract describes results, not gateway events. How an owner finds that a session was paid is its own choice, but it must find a paid session also when the customer never returns and no create arrives (R1) |
| P6 | The owner decides a cancellation by the `cancellationPolicy` that it wrote in the quote (section 7) |

## 3. Quote (PMS-API-06 and PMS-API-12)

**The request has these fields besides those of part 2, section 6, and part 3, section 7.**

| Field | Type | Required | Rule |
|---|---|---|---|
| `orderId` | string (UUID) | yes | The requester's order. It is unique only within the requesting squad, so the owner keys it with `requestingSquadCode` |
| `replacesOrderId` | string (UUID) | no | The order that this quote replaces (the customer changed the dates, the room or the guests, or the earlier quote expired). Booking Relay passes it on from PMS-API-06 to PMS-API-12 |
| `guests.adults`, `guests.children` | integer | yes | `adults` at least 1, `children` at least 0 (send 0 when there are none). The owner stores them with the `orderId` and the quote. It may refuse a number of guests above the capacity of the rooms asked for (`quantity` times the maximum occupancy of the room) with `INVALID_REQUEST` |
| `successUrl`, `cancelUrl` | string | yes | Where the customer returns after paying or cancelling. The owner passes them to its gateway and adds nothing to them, and accepts only origins of the table of section 8. Each is an absolute address of at most 500 characters, without user information, and the two differ from each other (the owner compares scheme, host, port, path and query, and ignores the fragment) |

**A successful quote has these fields besides those of part 2, section 6.**

| Field | Type | Rule |
|---|---|---|
| `payment.mode` | `PmsPaymentMode` | `OWNER_COLLECTED` |
| `paymentUrl` | string | An HTTPS address of the owner's payment page, on a domain of section 8. The requester sends the customer to exactly this address |
| `paymentSessionId` | string (UUID) | Issued by the owner. The requester stores it with the `quoteId` and the `orderId` and sends it back unchanged in the create |
| `cancellationPolicy` | string | Written by the owner. The requester shows it unchanged before the customer pays. The owner decides a cancellation by this text (section 7) |
| `expiresAt` | timestamp | 15 minutes after the quote |

**Rules**
- **One quote and one session for each order.** For one requesting squad and `orderId` the owner issues at most one successful quote with one payment session. The same request again returns the same quote, expiry, link and `paymentSessionId`. A different request under the same `orderId` is refused with `QUOTE_MISMATCH`.
- **No link, no quote.** If the owner cannot create the payment link, it answers `BOOKING_UNAVAILABLE` (`retryable` true) with a null payload. It never answers a quote without payment information.
- **A replaced order has one payable session.** For one order, at most one session can take a payment at any time. Before it issues a quote with `replacesOrderId`, the owner makes sure that the earlier session cannot take a payment, by one of two means: it closes or expires the session at its gateway (Stripe: a Checkout Session that is `open` can be expired; one that is `complete` cannot), or it records the earlier order as closed and never captures it (PayPal: a v2 order cannot be cancelled by API, and the owner captures, so an order that the owner does not capture takes no money). If it cannot do this, it issues no quote and answers in one of two ways:
  - `BOOKING_UNAVAILABLE` (`retryable` true, `details.reason` `PREVIOUS_SESSION_NOT_CLOSED`) when the earlier session is still open, or its payment is still being processed, or its state is unknown, also when the owner cannot look the earlier order up or has not finished recovering its records after a restart. A Stripe session that is `complete` is not enough to say that the earlier order was paid: the owner reads the `payment_status` of the session and the `status` of its PaymentIntent. Unless they show that the money was taken, the earlier order is processing or unknown, and the answer is this one. A payment that is being processed is not paid (section 4): the owner reconciles it first, and the requester does not open another payable session for that journey while it is processing or unknown.
  - `QUOTE_MISMATCH` (`retryable` false, `details.reason` `PREVIOUS_ORDER_PAID`) only when the owner has confirmed that the earlier order was paid: the money was taken (Stripe: `payment_status` `paid`; PayPal: the capture is `COMPLETED`).
  - The requester reads `details.reason` before `code`, so that it does not take `BOOKING_UNAVAILABLE` for "no room" or `QUOTE_MISMATCH` for "the quote differs". If the owner has closed the earlier session but fails to create the session of the new quote, it answers `BOOKING_UNAVAILABLE` without a `details.reason`.
- **After `PREVIOUS_ORDER_PAID` the requester stops asking for the replacement quote.** The earlier order can then end in one of two ways. The requester chooses one and applies it in the same way every time:
  - **It continues with the earlier order.** The requester sends the create of the earlier order when the customer comes back, and the earlier order is created as a normal booking. To change the choice, the customer cancels that booking.
  - **It gives up the earlier order.** After it has marked the earlier order as replaced, the requester never sends a create for it, also when the customer returns from the old tab. The payment of the earlier order is then unused, and the owner refunds it under section 5. The customer asks for a new quote, and the requester sends it **without** `replacesOrderId`: the earlier payment is confirmed paid, so the session of the earlier order is complete (Stripe) or captured (PayPal) and cannot take another payment, and there is nothing to replace, and the owner issues the quote at once as an ordinary quote. A quote that still carries the `replacesOrderId` of a paid order keeps getting `PREVIOUS_ORDER_PAID`. The refund of the earlier payment starts 5 minutes after `max(paid_at, expiresAt)` (R2), and the time that the gateway or the bank needs to return the money is not under the control of the owner.

  The owner does not depend on this choice. It creates the booking if a create arrives in time, and refunds under R2 if none arrives. A payment that still reaches the earlier session in a race is refunded by section 5. Example: the customer changes the dates and the owner calls expire on the old session. The call fails because the customer paid a moment earlier, and the owner confirms the payment. It answers `QUOTE_MISMATCH` with `PREVIOUS_ORDER_PAID`. A requester that continues creates the earlier order as a normal booking. A requester that gives up the earlier order sends no create, and the owner refunds the payment after the time of R2.
- **`replacesOrderId` has a meaning only for the owner that issued the earlier quote.** When the customer changes to a room of another owner, the requester does not send `replacesOrderId`. The earlier session expires by itself, and a payment that still reaches it is refunded by the earlier owner under section 5. The requester marks the earlier order as replaced before it asks for the new quote, and after that it never sends a create for the earlier order, also not from a job and also when the customer returns from the old tab or pays there. When a create of the earlier order is already queued or sent, that order is not replaced: the requester resolves the create, and a booking that was made stays until the customer asks to cancel it (the requester never cancels by itself, K84). A booking with the new owner is then a separate booking.
- **An earlier order for which the owner holds no payment attempt.** The owner treats a request with `replacesOrderId` as an ordinary quote only when it can confirm that no payment attempt was ever created for `(requestingSquadCode, replacesOrderId)`: the lookup succeeded, its records are complete, and they show no payment session and no unfinished attempt to create one. When the lookup fails, the recovery after a restart is not complete, or the earlier session might still take a payment, the answer is `BOOKING_UNAVAILABLE` with `PREVIOUS_SESSION_NOT_CLOSED`, with no new quote and no new link. A missing record that the owner cannot confirm in this way counts as unknown.
- **One payable successor.** For one requesting squad and `replacesOrderId`, at most one new order gets a payment session, also when the owner holds no payment attempt for the replaced order. Before it issues the quote, the owner claims `(requestingSquadCode, replacesOrderId)` for the new `orderId`, durably and atomically, so that two requests that overlap cannot both pass; how it does this is its own choice. The claim binds while the claiming order has a session, while a request of that order is being handled, or while the result of a session creation for it is not known. During that time a request with another `orderId` that replaces the same order gets `INVALID_REQUEST` (`retryable` false) and no session. At any other time a request with another `orderId` takes the claim over, atomically. So a claiming request that was refused for good, by the owner or by Booking Relay, which the owner may never see (for example `ROOM_NOT_FOUND` after the subscription ended), does not block the next order. Before it creates a session, the owner checks that the claim is still that of this order. An unchanged replay of a claiming request that has a session returns the same quote and session, also after a restart or a recovery.
- **One replacement at a time.** For one earlier order the requester has at most one request that replaces it. It resends that request unchanged (same `orderId`, `replacesOrderId`, content and `correlationId`) when it gets no answer or a retryable error. A retryable error at the quote step is not stored as the response of its `correlationId`, neither by the owner nor by Booking Relay: each resend is forwarded and checked again, also after the four attempts of one round (part 2, section 4.3). Once the owner has verified that the earlier session is closed without payment, it issues the new quote, and every later replay returns that same quote, link and `paymentSessionId` (see "One quote and one session for each order" above). The requester does not ask for a second replacement of the same order while the first is not answered.
- **An expired quote.** Closing the session at `expiresAt` is best effort and not required. What is required is that a payment that is made after `expiresAt` is refused with `QUOTE_EXPIRED` and refunded in full.
- **`QUOTE_SUPERSEDED` comes only at the create step (PMS-API-13),** for a payment of an order that a newer quote has replaced. At the quote step the owner answers only `INVALID_REQUEST`, `QUOTE_MISMATCH` and `BOOKING_UNAVAILABLE`. After `QUOTE_SUPERSEDED` the requester sends no create for the replaced order. If a create still arrives, the owner refuses it with `QUOTE_SUPERSEDED`.

**Examples of a replacement.** A Squad 9 customer changes the dates of a Squad 4 room, so the request has `orderId` O2 and `replacesOrderId` O1. Both are also sandbox test cases of an owner.

*No earlier payment attempt, confirmed.* The quote request of O1 was refused with `NOT_ENOUGH_ROOMS`, so no session was created. The lookup of `(SQUAD-9, O1)` succeeds on complete records and shows no session and no unfinished attempt. The owner issues an ordinary quote for O2 with one new link.

*Restart while the old link can still be paid.* O1 has the open session S1. The owner restarts and cannot look O1 up until its recovery ends.

| Step | What happens | Answer to the request of O2 | New sessions so far |
|---|---|---|---|
| 1 | The request of O2 arrives during the recovery | `BOOKING_UNAVAILABLE`, `PREVIOUS_SESSION_NOT_CLOSED` | 0 |
| 2 | The same request is sent again, three times | The same answer each time | 0 |
| 3 | The recovery ends, and the owner expires S1 and verifies that no money was taken. The customer asks again, so the requester sends the same request in a new round | The quote of O2 with the session S2 | 1 |
| 4 | The same request is replayed | The same quote, link and S2 | 1 |

If the customer had paid S1 before step 3, the answer would be `QUOTE_MISMATCH` with `PREVIOUS_ORDER_PAID`, and there would be no new session.

*Two replacements at once.* The session of O1 is closed, and requests of O2 and of O3 that both replace O1 overlap. The owner records the claim for O2 first and issues its quote with the session S2. The request of O3 gets `INVALID_REQUEST` and no session. A replay of the request of O2 returns the same quote and S2, also after a restart.

## 4. Create (PMS-API-07 and PMS-API-13)

**The `payment` object of a create has only these fields:** `mode` (`OWNER_COLLECTED`) and `paymentSessionId` (the value from the quote). The fields `status`, `amount`, `capturedAt`, `collectedBySquadCode`, `gateway`, `reference` and `payoutReceiver` of the earlier flow are removed. The requester sends the create when the customer returns through `successUrl`, unless it has marked the order as replaced (section 3). It **may** also send it from a job, within 1 minute after `expiresAt`, when the customer opened `paymentUrl`, did not return, and the order was not replaced (messages 16, 20 and 24), so that a customer who paid and closed the tab gets the room and not only a refund. In both cases it sends no new create after `expiresAt` plus 3 minutes (section 5). A return through `cancelUrl` itself creates nothing and cancels nothing.

**The owner verifies the payment itself.** When it reads a create, the owner asks its gateway about the session, and does not rely only on a notification. A customer who returns through `successUrl` has not proved that the payment succeeded. The owner checks that the session was not used before, belongs to this requesting squad, this `orderId` and this quote, has the right amount and currency, and that the guests of the create match the quote. A create that arrives after `successUrl` is not refused as "not paid" when the customer has paid.

| Situation | Answer | Refund |
|---|---|---|
| Valid, in time, rooms free | `OK`, booking `PENDING_APPROVAL` | none |
| `requestingSquadCode`, `orderId`, `quoteId` and `paymentSessionId` do not match one record: a failed binding ("Identity and binding" below) | `QUOTE_MISMATCH`, without `keyClosed` | none: nothing is created, closed or refunded |
| The create is bound to its order, but the room, dates, quantity or guests differ from the quote | `QUOTE_MISMATCH` | the owner refunds the verified payment of that order only (section 5) |
| The customer paid after `expiresAt` | `QUOTE_EXPIRED` | in full |
| The unused payment was already refunded (section 5) | `QUOTE_EXPIRED` with `details.reason` `UNUSED_PAYMENT_RECOVERED` and `details.keyClosed` `true` | already done |
| The quote was replaced by a newer order | `QUOTE_SUPERSEDED` | in full |
| No room left when the create arrives | `NOT_ENOUGH_ROOMS` | in full |
| Amount or currency differ from the quote | `PAYMENT_AMOUNT_MISMATCH` | in full |
| The session is still open, and the customer has neither paid nor approved it, when the create arrives, for example a create from the job of the requester | The owner first closes the session, as for a replaced order (section 3), verifies that no money was taken, and then answers `PAYMENT_NOT_COMPLETED`, with `keyClosed` as below. When it cannot close the session or verify it, the payment state is unknown (the last row). A PayPal order that is `APPROVED` is not unpaid: the owner captures it and goes on (R2) | none (nothing was paid) |
| The session expired without payment, or the payment was declined or voided at the gateway | `PAYMENT_NOT_COMPLETED` | none (nothing was paid) |
| Wrong input (address, missing field, wrong mode, guests in the wrong format) | `INVALID_REQUEST` (`retryable` false) | none |
| The owner cannot tell yet whether the customer paid: the gateway cannot be asked, or the payment is pending or processing (for example a PayPal capture that is `PENDING`, or a Stripe session that is complete but whose payment is still processing) | `BOOKING_UNAVAILABLE` (`retryable` true) before the deadline, on the Provider Portal leg only: Booking Relay does not pass it to the requester, which gets `OUTCOME_UNKNOWN` (part 2, section 7). A resend keeps the key, the data and `deadlineAt`. After `deadlineAt` plus 5 seconds the owner answers a bare `BOOKING_NOT_FOUND` (below). A pending payment is never `PAYMENT_NOT_COMPLETED` | none yet; if the payment completes later and no booking was made, it is an unused payment (section 5) |

- **A pending payment keeps its order.** While a payment of an order is pending or its result is unknown, the owner keeps that order and that payment attempt. The requester recovers the same order. The owner issues no replacement session for it (section 3). While it is so, every owner, also one that otherwise closes the key before each `BOOKING_NOT_FOUND`, answers a create after the deadline with a bare `BOOKING_NOT_FOUND`: a `keyClosed` there would end the order as failed while the money is not yet accounted for. The owner does not store that reply as the result of the key, so a later resend is judged again once the payment is known.
- **The binding comes first.** The owner may look up `pmsBookingId` first (part 3, section 8), but it checks the binding before it returns a stored result and before every other rule of the table. A request that fails the binding gets `QUOTE_MISMATCH` with a null payload and no booking data, and the stored result stays as it is. For a stored result, `(requestingSquadCode, orderId)` must also be the pair stored with that `pmsBookingId`. When the key already has a result or a create that is still running, this `QUOTE_MISMATCH` refuses that request only: it is not the result of the create, and no `CREATE_RESOLVED` follows from it. A correctly bound replay gets the original result. Booking Relay makes the same check against its routing record (part 2, section 10) before it returns a stored result to the requester. The rows below the failed-binding row apply only to a create that is bound to its order and whose key has no stored result: a stored result is returned as it is.
- **A refusal after the money arrived** (a bound create only). The answer carries `error.details.refund` (section 6). It may also carry `error.details.refunded`, true only when the owner has verified, before it answers, that the refund succeeded. The requester decides from `refund.status`, not from `refunded`.
- **`keyClosed`.** When the owner refuses a create and is sure that no booking will ever be made for that `pmsBookingId` (the payment was refunded, or the customer did not pay and the session is closed), the refusal carries `error.details.keyClosed` `true`, and the owner stores the closed key for good. For Squad 10's Provider Portal the flag is optional for M1: without it an unpaid order whose refusal arrives after a resend stays `OUTCOME_UNKNOWN` and Booking Relay keeps reconciling, and a paid order still ends through the refund message of section 6.
- **Deadline.** The owner creates no booking after `deadlineAt` plus 5 seconds (part 2, section 4.3).
- **The gateway cannot be asked.** The owner retries until `deadlineAt` plus 5 seconds. If it still cannot verify, it neither creates the booking nor refuses with "not paid". Before the deadline it answers `BOOKING_UNAVAILABLE` (`retryable` true). After `deadlineAt` plus 5 seconds it answers a bare `BOOKING_NOT_FOUND`, without `keyClosed`, so Booking Relay keeps `OUTCOME_UNKNOWN` and reconciles. The owner refunds only after it has verified that the session was paid and it is sure that no late create can book (section 5). A case that lasts long goes to manual support. This replaces the earlier timeout rule (Team 20's proposal, accepted by Team 17).
- **Customer data.** The owner deletes the contact data (`email`, `phone`, `countryCode`) that it received in a create that it refused, when it answers. It may keep the `customerName` (`customer.fullName`) of that create, to record a refused booking and to handle the refund. No `customerId` is ever sent (part 2, section 3). This follows Squad 4's design and is a narrower reading than the earlier rule (confirmed by Team 18 in message 49).
- **Identity and binding.** The owner keeps one record for each order, kept for the refund too. The key is the pair `(requestingSquadCode, orderId)`. `requestingSquadCode` is the `squadCode` of the envelope of the requester, which Booking Relay has authenticated by the Kafka principal of the Customer Portal and passes to the owner in every message of the order. The record holds the `quoteId`, the `paymentSessionId`, the room, the dates, `quantity`, the guests, the amount and `expiresAt`. A create is bound to the order only when `requestingSquadCode`, `orderId`, `quoteId` and `paymentSessionId` all match that record. The name of the customer is **not** part of the binding: the quote carries no name and the create carries `customer.fullName` as data of the booking. Whatever does not match gets `QUOTE_MISMATCH` and nothing else happens: no booking, no closure of any key and no refund of any order, neither of the order that the create names nor of the order that its session or quote belongs to. The refusal carries no `keyClosed` and no `refund`, also from a Provider Portal that otherwise records every refusal as closed (part 3, section 3). An unused payment is always reconciled against its own verified order (section 5).

**Example of a wrong session.** Squad 9 has two orders with a Squad 4 owner. Order A is paid (360 USD, session SA) and has no booking yet. Order B is paid (240 USD, session SB). By a fault of the requester, the create of order B carries `paymentSessionId` SA.

| Record | After the refusal |
|---|---|
| The create of B with SA | `QUOTE_MISMATCH`, no `keyClosed`, `refund` null |
| Order A and its 360 USD | Unchanged: not closed, not refunded. The correct create of A still books it in time |
| Order B and its 240 USD | Not closed and not refunded by this refusal. The create of B ends with `QUOTE_MISMATCH`, so no booking follows it, and the 240 USD is an unused payment of B, verified and refunded under R2 |

The same holds for a key that already has a result. Order A is now booked, and a replay of its create carries SB instead of SA. The answer is `QUOTE_MISMATCH` with no booking data: the booking of A is not closed, nothing is refunded, and order B is not touched. The same replay with SA returns the original booking.

If the create of B had carried SB but other guests than the quote of B, it would be bound to B: the answer is `QUOTE_MISMATCH`, and the owner refunds the 240 USD of B. Order A is not touched.

## 5. Refund of an unused payment (rules R1 to R8)

| # | Rule |
|---|---|
| R1 | A payment into the session of an `orderId` for which the owner holds no booking is an **unused payment**. The owner finds it without the customer's browser: by a notification of its gateway, and by a scan that does not depend on any notification. The scan covers **every order of the owner that has no booking and no completed refund, whether or not its key is closed** (a cancellation closes the key and the booking, not the payment), also when the gateway already shows the session as complete and the notification was lost. It starts at the `expiresAt` of the order, not at `paid_at`, and repeats until the order has a booking or its refund is complete. A refund that ended as `REFUND_FAILED` counts as complete: the owner starts no new refund for it. When the scan finds a paid session and cannot read its `paid_at`, it uses the moment of detection (R2 and section 10, point 3) |
| R2 | The owner refunds an unused payment **5 minutes** after `max(paid_at, expiresAt)`, and never before the payment is completed at the gateway. `paid_at` is the moment the customer paid, as verified by the owner; **a payment is in time when `paid_at` is not later than `expiresAt`, and the moment it is completed or captured does not matter.** For Stripe `paid_at` is the `created` time of the verified event. For PayPal it is the moment the customer approved the order, taken from the verified approval event (`CHECKOUT.ORDER.APPROVED`); the owner captures after it has verified the approval. The `create_time` of the capture is not used, because the owner captures later than the customer approves, and the `create_time` of the order is not used either. If that time cannot be read, a fallback applies (section 10, point 3). The same value decides `QUOTE_EXPIRED` at create (section 4). Example: the customer approves a PayPal order at 14:59, the quote expires at 15:00, and the capture, created as pending at 14:59, completes at 15:02. The payment is in time (`paid_at` 14:59). A create that Booking Relay forwards at 15:01 gets `BOOKING_UNAVAILABLE` while the capture is pending, and the requester gets `OUTCOME_UNKNOWN`. The deadline of that create (`deadlineAt` plus 5 seconds, here about 15:01:35) does not move on a resend, so a resend at 15:01:50, while the capture is still pending, gets a bare `BOOKING_NOT_FOUND` and makes no booking. The capture completed at 15:02 and no booking exists, so the payment is unused: the owner refunds it at 15:05 (5 minutes after `max(paid_at, expiresAt)`). The create ends as `FAILED` with `NOT_CREATED` on a later resend that the owner answers with `keyClosed` `true`, or at the latest when the refund is `REFUNDED` (section 6) |
| R3 | The refund is the full amount |
| R4 | For one `orderId` a refund and a create exclude each other, also against a create that is already running. **Before the owner sends the refund order it records the key of the order as closed** (`requestingSquadCode` and `orderId`, and the `pmsBookingId` of a create that is running), in the same database transaction that records the duty to refund (`REFUND_PENDING`, section 6). A create that arrives or is still running afterwards cannot book the room (R5). The requester only shows the outcome of section 6: it never starts, pays or repeats a refund of a room of another squad |
| R5 | A create that arrives after the refund is refused with `QUOTE_EXPIRED`, `details.reason` `UNUSED_PAYMENT_RECOVERED` and `details.keyClosed` `true` |
| R6 | When a create that is bound to its order (section 4) is refused for any reason after the money of that order arrived, the owner refunds the payment of that order as in section 6. A create that fails the binding starts no refund |
| R7 | The owner never refunds an order whose payment it has not verified |
| R8 | **The refund is one operation that can be recovered.** In the same transaction in which the owner records `REFUND_PENDING` (R4), it creates one refund operation key for the order. It uses that key as the idempotency key at the gateway (Stripe: `Idempotency-Key`; PayPal: `PayPal-Request-Id`), may copy it into the metadata of the refund so that it can find the refund again, and stores the gateway reference of the refund as soon as it knows it. After a lost refund response, or after a restart, the owner first looks for a refund of that payment by the key or by the stored reference, and only then sends the refund order again, so there is never a second refund. A lost capture notification is covered by R1. Expected result of both cases: one refund, no booking, and no payment call by the requester |

Numbers for the owner. The requester sends no new create after `expiresAt` plus 3 minutes, and the owner may still create until `sentAt` plus 35 seconds of that attempt, so every valid create ends within 4 minutes and 19 seconds of `expiresAt`. The 5-minute mark comes after that, but R4 is still required because a create may be running.

## 6. Refund outcome (`pms.reservation.payment.outcome`)

The owner sends one message each time the refund state of an `orderId` changes, also for the refund of section 5. Booking Relay reads the topic and passes the result on to the requesting squad as `FUNDS_UPDATED` on `pms.booking.outcome`, with `funds.movement` `OWNER_REFUND`.

| Field | Rule |
|---|---|
| Topic and key | `pms.reservation.payment.outcome`, key `orderId`. Produced by the owner, read by Booking Relay |
| Envelope | The envelope of part 3, section 4.1: `type` `PartnerPaymentOutcomeChanged`, `source` `PP`, `squadCode` the squad of the owner, `status` `OK` also when the refund failed (the failure is in `paymentStatus`), `correlationId` the one of the quote of the order, for tracing only: Booking Relay routes by the stored order, not by it |
| `orderId` | The key |
| `requestingSquadCode` | The squad of the order, because `orderId` is unique only within it |
| `paymentSessionId` | The session |
| `version` | An integer that grows for each order. See below |
| `paymentStatus` | `REFUND_PENDING`, `REFUNDED` or `REFUND_FAILED`. Booking Relay reports `PENDING`, `SUCCEEDED` and `FAILED` to the requester |
| `amount` | The refund, as `Money` |
| `reason` | `UNUSED_PAYMENT_RECOVERED` for an unused payment. Only a message with this reason **and** `paymentStatus` `REFUNDED` ends a create with `FAILED` and `failureCode` `NOT_CREATED`, and only when the owner has verified the refund of the full amount and has durably closed the key of the create (R4). A message with `REFUND_PENDING` or `REFUND_FAILED` never ends a create: the create stays `OUTCOME_UNKNOWN` and the requester shows the refund state from `funds`. Booking Relay ends the create with a **separate** `CREATE_RESOLVED` outcome with its own `outcomeId`; the `FUNDS_UPDATED` of the same message updates funds only. If the order already ended as `CANCELLED`, that result stays (part 2, section 9) |
| `failureReason` | Only with `REFUND_FAILED`. One of `CARD_UNUSABLE`, `INSUFFICIENT_FUNDS`, `GATEWAY_DECLINED`, `GATEWAY_UNAVAILABLE`, `OTHER` |
| `occurredAt` | When the **owner** changed the state, not when Booking Relay read it |

- **`version`.** A durable counter for each `orderId`, increased in the same database transaction that records the refund state. A Kafka offset is never the `version`. The same counter fills `refund.version` in the answers of a create and a cancellation. The requester keeps only the message with the highest `version`.
- **`failureReason` is a code,** not the text of the gateway. The owner keeps gateway details in its own controlled log. How the failures of Stripe map to these codes is in part 3, section 16.
- **`REFUND_PENDING`** means that the owner has durably recorded its duty to refund this amount and is carrying it out, also when the gateway has not yet accepted the refund order. The owner keeps trying until `REFUNDED` or `REFUND_FAILED`.
- **`REFUNDED` can still change once.** A gateway can report a refund as succeeded and return it minutes later (Stripe: the refund is `succeeded`, then `failed` with a `refund.failed` event; the test card `pm_card_refundFail` shows it in the sandbox). When the owner has confirmed the failure at its gateway, it sends `REFUND_FAILED` for the same refund with a higher `version`, and Booking Relay reports `FAILED`. Until then it keeps `REFUNDED`. The requester keeps the message with the highest `version`, tells the customer once that the refund failed, and keeps `FAILED` when an older `SUCCEEDED` arrives late. The owner creates no second refund and leaves the booking result and the free rooms as they are (Squad 4, answer to message 42, point 2.3).
- **`REFUND_FAILED` is the last state of a refund.** While the owner retries it keeps `REFUND_PENDING`. It sends `REFUND_FAILED` when it stops trying, and sends it at once for an error that retrying cannot help (`CARD_UNUSABLE`). After `REFUND_FAILED` it sends nothing more for that refund. **The 24-hour rule:** 24 hours after the first attempt the owner stops resending and reconciles with its gateway. The 24 hours are the same for every gateway: Stripe keeps an idempotency key for at least 24 hours, and PayPal's documentation says that a refund can be repeated with the same `PayPal-Request-Id` for up to 45 days. It looks the refund up by its gateway refund ID, or, when it never received one, by the original payment at the gateway, and compares the result with the refund request it stored. It sends `REFUND_FAILED` only when it has confirmed the failure: the gateway reports the refund as failed, or the owner has confirmed that no refund exists because the gateway was unavailable for every attempt (`failureReason` `GATEWAY_UNAVAILABLE`). One empty lookup is not enough. While the result is unclear the owner keeps `REFUND_PENDING` and continues through webhooks and the gateway's request history. A refund that the gateway holds as pending may stay `REFUND_PENDING` (Squad 4 notes that Stripe can hold one for up to 45 days). The 26-hour reminder below is the safety net (Squad 4, answer to message 42, point 2.2).
- **A failed refund does not end the duty of the owner.** After `REFUND_FAILED`, also one that follows `REFUNDED`, the customer is still owed the money. The operator of the owner returns it outside this contract and records it with the order. The contract sends no further message, so the requester keeps the refund state `FAILED`.
- **Silence after 26 hours.** When a refund is still `PENDING` after 26 hours, the requester asks Booking Relay to publish the message again (part 2, section 10). If there is still nothing, Team 18 or Team 19 tells Team 17 the `squadCode` of the owner and the replay request reference, without order data, and Team 17 reminds the contact of that squad. Team 17 only reminds and cannot make the owner answer.

- **The `refund` object on the Provider Portal leg.** The answer of a cancellation or of a refused create, a cancellation by the receptionist (part 3, section 10), and Booking Relay's copy of the outcome, carry the refund in one shape: `amount` (`Money`), `status` (`REFUND_PENDING`, `REFUNDED` or `REFUND_FAILED`), `version` (the counter above) and `failureReason` (only with `REFUND_FAILED`). It is null when there is no refund. Booking Relay turns it into `funds` for the requester: `movement` `OWNER_REFUND`, `status` `PENDING`, `SUCCEEDED` or `FAILED`, and the same `version`.
- **Booking Relay verifies and stores the owner's messages.** It accepts a message of this topic only from the principal of the Provider Portal that owns the order, the squad that issued the quote for `(requestingSquadCode, orderId)`. A message from another principal is dropped and logged. It stores each accepted message under `(requestingSquadCode, orderId)` with its `version`, also when it never read a create and `pmsBookingId` and `bookingId` are both null. The replay of part 2, section 10 finds the messages by that pair, and a replay publishes the stored messages again with the same `outcomeId` and `version`.
- **The `version` orders funds only.** It decides which refund message the requester keeps. It never orders or replaces a booking outcome (`CREATE_RESOLVED`, `BOOKING_CONFIRMED`, `BOOKING_CANCELLED`, `CANCELLATION_REFUSED`), which follow their own rules in part 2, section 9. The owner never gives one `version` to two different contents. If Booking Relay or a requester sees the same `version` with different content, it keeps the message that it applied first, ignores the second, and tells the operator.


- **Example for the requester (replay of one order).** The requester keeps one refund state for each `(its own squad code, orderId)` and applies the `version` of the owner, also when the order has no `pmsBookingId` or `bookingId`. Booking Relay passes each message on as `FUNDS_UPDATED` with the `version` of the owner unchanged. One outcome of this order, the last of the messages below, looks like this (the other fields of part 2, section 9 are null):

```json
{
  "outcomeId": "b7e4c1d2-5a93-4f68-9c0e-2d1a8b3f7e65",
  "type": "FUNDS_UPDATED",
  "orderId": "5d2a8f1c-7b3e-4c9d-a6f2-8e1b4c7d0a93",
  "pmsBookingId": null,
  "squadCode": "SQUAD-4",
  "bookingId": null,
  "version": 3,
  "funds": {
    "movement": "OWNER_REFUND",
    "status": "FAILED",
    "amount": { "currency": "USD", "value": "360.00" },
    "reference": null,
    "failureReason": "GATEWAY_DECLINED"
  },
  "occurredAt": "2026-12-15T10:20:00Z"
}
```

| Arrives | `version` and `funds.status` | What the requester does |
|---|---|---|
| 1 | 1, `PENDING` | Shows "refund in progress". The create, if it was unknown, stays `OUTCOME_UNKNOWN` |
| 2 | 2, `SUCCEEDED` | Shows "refunded". Changes funds only, never the result of the booking |
| 2, then a separate message | `CREATE_RESOLVED` `FAILED` with `NOT_CREATED`, with its own `outcomeId` | Booking Relay sends it only when message 2 has `UNUSED_PAYMENT_RECOVERED` and the create was `OUTCOME_UNKNOWN` (`reason` above). The requester ends the create on this message, not on the funds message |
| 3 | 3, `FAILED` | Takes it because `version` 3 is higher. Shows the failure and tells the customer **once**. Does not ask for a refund, and changes neither the end of the order nor the inventory |
| 4, a replay of 2 | 2, `SUCCEEDED` | Ignores it: its `version` is lower than 3 |
| 5, a duplicate of 3 | 3, `FAILED`, same `outcomeId` | Ignores it: already applied, no second notice |
| 6, `version` 3 again with different content | 3, `SUCCEEDED` after the applied `FAILED` | Keeps `FAILED`, ignores the second message, and tells the operator: the owner broke the rule that a `version` is never reused |


## 7. Cancellation (PMS-API-08 and PMS-API-14)

For a room of another squad the requester always sends the cancellation, and **the owner decides** by the `cancellationPolicy` of the quote. The earlier rule that the requester applies the cancellation rules before it sends is replaced.

| Item | Rule |
|---|---|
| `requestedAt` | A new field of the cancellation request, UTC. The time at which the requester's backend received the customer's request. The owner judges the deadline by `requestedAt`, not by `sentAt`. Booking Relay passes the value on unchanged in resends and reconciliation, and the requester resends with the same `requestedAt` until it has a final result |
| A wrong value | Booking Relay refuses with `INVALID_REQUEST` if `requestedAt` is later than the time it read the request plus 5 seconds of clock tolerance |
| Refusal by the policy | `CANCELLATION_NOT_ALLOWED` (`retryable` false), a final result. `BOOKING_ENDED` stays for a booking whose last day has passed. The owner judges "check-in" at the check-in date and time of the branch. The refusal may carry `error.details.denyReason`: `PAST_CHECKIN` (a confirmed booking and `requestedAt` at or after check-in) or `INVALID_STATUS` (the booking is in another state that cannot be cancelled). A requester that does not find it shows its general text. A refusal carries `refund` null (part 3, section 9) |
| Binding to the order | The cancellation that Booking Relay sends to the owner carries `requestingSquadCode` and `orderId` besides `pmsBookingId` (part 3, section 9). The owner resolves it by that pair, so a cancellation before any create is tied to the original order, quote and session. An order that is not found, or a `pmsBookingId` that belongs to another order or requester, gets `INVALID_REQUEST` and changes nothing |
| `createUnresolved` | A new optional boolean in the cancellation that Booking Relay sends to the owner. It is present only when `true`. Booking Relay sets it when the create of that order has no final result. The state of a create belongs to Booking Relay, and the owner does not infer it. With the flag the owner accepts the cancellation and refunds in full, without judging the policy. The order of guarantees: the owner records the cancellation first and bars any later create with the same `pmsBookingId`, then refunds. A refund and a late create never both happen for one order (R4). Booking Relay does not send the flag to `SQUAD-4`: that Provider Portal judges every cancellation by the `cancellationPolicy` of the quote and by `requestedAt`, and refunds in full for a booking that is `PENDING_APPROVAL`, or confirmed and cancelled before check-in. It treats a cancellation with and without the flag in the same way (Squad 4, answer to message 42, point 2.1). For a room of Squad 4 the requester may let the customer ask for a cancellation while the result is unknown, says that the money comes back if the cancellation is accepted, and says "refunded" only on a successful refund result |
| The answer | Carries the refund: `refund.amount` and `refund.status` `REFUND_PENDING` as in section 6, or says clearly that there is no refund. Booking Relay reports it to the requester as `funds`, with `movement` `OWNER_REFUND` or `NONE`. The amount and the currency must be exact |
| Once only | A cancellation of a booking that is already `CANCELLED` returns the stored result |
| `CANCELLATION_REFUSED` | For each final refusal (`CANCELLATION_NOT_ALLOWED`, `BOOKING_ENDED`, `INVALID_REQUEST`) Booking Relay sends exactly one outcome of this type on `pms.booking.outcome`, even when the owner answered in time. It is not sent only after `OUTCOME_UNKNOWN`. It carries the refusal code and the `denyReason` (part 2, section 9) |

Example of `createUnresolved`: Linh paid 360 USD, the owner created the booking and then stopped, so the requester shows "result unknown". 30 minutes later Linh asks for a cancellation to get her money back. Booking Relay knows that the create is still open and sends the cancellation with `createUnresolved` `true`. The owner accepts it and refunds 360 USD without judging the policy (a policy that refunds nothing so close to check-in would otherwise give her nothing for a booking she was never told about).

## 8. Return addresses and payment domains

One table in this contract, for each requesting squad and each environment. The owner does not hard-code its own list. The requester supplies the addresses, and the owner accepts a `successUrl` and a `cancelUrl` only if their origin (scheme, host and port) matches the row of the requesting squad. The path and the query belong to the requester and may carry its order.

| Requesting squad | Environment | Address rule | Status |
|---|---|---|---|
| `SQUAD-9` | dev | Any port of `localhost`, `http` allowed | Agreed (messages 20 and 28) |
| `SQUAD-9` | production | Origin `https://app-cp.roomscanner.me` (the web Customer Portal of Squad 9). Squad 9 has no separate demo environment: its development runs on Docker Compose at `localhost` (the dev row) | Filled by Team 17 on 15/12/2026 from the domain table of Squad 9. Team 18 confirms |
| `SQUAD-10` | dev | Any port of `localhost`, `http` allowed | Proposed by Team 19 (message 50), accepted by Team 17 |
| `SQUAD-10` | test, demo, production | HTTPS addresses | Not decided yet. Team 19 gives a date and adds the rows (open point 4) |

In demo and production only an HTTPS origin of the table is accepted. In dev the owner accepts `http` and any port of `localhost`, for a requester that has a dev row.

**Payment page domains of an owner.** Each owner lists the domain of its payment page by squad and environment, and the requester accepts a `paymentUrl` only on a listed domain.

| Owner | Environment | Domain |
|---|---|---|
| `SQUAD-4` | test, production | `https://checkout.stripe.com` |
| `SQUAD-10` | test, production | `https://checkout.stripe.com`, the default domain of a Stripe Checkout Session (`url`). Team 20 confirmed that its Provider Portal uses hosted Checkout Sessions without a custom domain or a Payment Link (`Quang6574` on PR #16, 17 December 2026) and tells Team 17 before it changes this |
| `SQUAD-9` | test | `https://www.sandbox.paypal.com` (the PayPal sandbox approval page, `/checkoutnow?token=<order id>`, as in PayPal's Orders v2 documentation) |
| `SQUAD-9` | production | `https://www.paypal.com` (the live approval page, same path as the sandbox. Team 17 confirms it with the first live order) |

## 9. Errors

| Code | Retryable | Meaning | Operations |
|---|---|---|---|
| `INVALID_REQUEST` | false | **New.** General wrong input: an address that is not allowed, a missing field, a wrong mode, guests in a wrong format, `requestedAt` too late, a second replacement of an order that another order already claims (section 3) | Quote, create, cancel |
| `QUOTE_SUPERSEDED` | false | **New.** The quote was replaced by a newer order | Create |
| `CANCELLATION_NOT_ALLOWED` | false | **New.** The cancellation policy of the owner does not allow it | Cancel |
| `QUOTE_MISMATCH` | false | **Extended.** Also the guests, the session, the quote or the order differ from the quote of that order, and now also at the quote step. At the create, a failed binding refunds nothing (section 4) | Quote, create |
| `QUOTE_EXPIRED` | false | **Redefined.** The payment came after `expiresAt`, or an unused payment was already recovered. No longer judged by `payment.capturedAt` | Create |
| `PAYMENT_NOT_COMPLETED` | false | **Redefined.** The payment is known to be unpaid: the session expired without payment, or the payment was declined or voided. Never used for a payment that is pending or whose state is unknown (section 4) | Create |
| `PAYMENT_AMOUNT_MISMATCH` | false | The amount or the currency differs from the quote (name unchanged) | Create |

**`details.reason` at the quote step.** `BOOKING_UNAVAILABLE` and `QUOTE_MISMATCH` can carry `details.reason` `PREVIOUS_SESSION_NOT_CLOSED` and `PREVIOUS_ORDER_PAID` (section 3). The requester reads `details.reason` first. The two values add no new error code.

**Removed from the create:** `capturedAt`, `payment.status`, `payment.amount` and `payment.collectedBySquadCode`. The values `CAPTURED_HELD` and `BOOKING_NOT_CREATED` are **not** adopted.

## 10. Open points

1. **Squad 4's wording.** Squad 4 delivered the wording of the quote request, the cancellation answer and the refund outcome for its side on 15 December 2026. Part 3, section 16 holds what is specific to its Provider Portal (Stripe). The rules that every owner follows are in this part: `denyReason`, `refunded`, the origin rule and the limits of `successUrl` and `cancelUrl`, `REFUND_FAILED` in R1, the capacity check of the guests and the failure of the lookup in section 3. Team 17 reports each of them to Team 18, Team 19 and Team 20 before the merge.
2. **Settled with Squad 4 (answer to message 42, 15 December) and confirmed by the requesters.** `REFUNDED` can change once to `REFUND_FAILED` (section 6), `REFUND_FAILED` is sent only after the failure is confirmed (section 6), and Booking Relay does not send `createUnresolved` to `SQUAD-4` (section 7). Team 18 (message 49) and Team 19 (message 51) confirm that a Customer Portal can take a `FAILED` with a higher `version` after a `SUCCEEDED`, and tell the customer once. Squad 4 (message 54) agrees with the rule of one payable session for each order, and its points are in section 3. Team 20 can implement `createUnresolved`: Booking Relay sets it, and its Provider Portal records the cancellation first and bars a late create before it refunds; it also asked for one consolidated requirements file (`Quang6574` on PR #16, 17 December 2026). Team 20 still answers whether it can do the rule of one payable session in full or only by refusing every quote that has `replacesOrderId` (message 47, B1).
3. **`paid_at` of PayPal.** Defined in R2 as the approval time of the order, from PayPal's Orders v2 documentation. It has not been run against the PayPal sandbox, and the merge does not wait for that run. Team 17 runs it as part of the testing of its own Provider Portal and corrects this part if the result differs. Two fallbacks apply until then, and after it where the sandbox shows that they are needed:
   - **The approval time cannot be read.** If the verified approval event does not carry a time that the owner can read, the owner uses the moment at which it first sees the order as approved, from the event or from reading the order at PayPal, whichever comes first. This moment is never earlier than the real approval, so a payment can only look later than it was. The cost is a payment that is refunded as late although the customer approved in time, which is the safe side: no booking is made on a payment that was not in time, and no money is lost.
   - **A capture stays `PENDING`.** The result stays unknown (section 4). The owner makes no refund and no create for it, and issues no replacement session. Team 17 proposes that a capture that is still `PENDING` after 24 hours is reported to the operator of the owner, who checks it at PayPal. The owner refunds under R2 when the capture completes, and treats the payment as not made when PayPal denies or reverses it. The value of 24 hours is a proposal.
4. **Squad 10's rows.** The test, demo and production addresses of Squad 10's Customer Portal (Team 19). The payment page domain of its Provider Portal is confirmed (section 8).
5. **Squad 9's production row** is filled with the origin of the web Customer Portal. Squad 9 has no demo row. Team 18 confirmed the row on 15/12/2026 (message 73).
6. **Rating** between the two Customer Portals (part 3, section 11) is not changed by this part.
7. **A proposal of Squad 4 for the requesters, confirmed by Team 18 and for the design only by Team 19.** A Customer Portal asks for an order O3 to replace O1 only after the request for O2 was refused for good. Until then, after a request that was not answered or a retryable error, it sends O2 again with the same `orderId`, `replacesOrderId`, content and `correlationId`. When the create of O1 was already queued or sent, it resolves that create, and cancels the booking if one was made, before it asks for the replacement. Team 18 (Squad 9) confirms this rule (message 73): its Customer Portal marks O1 as replaced before it asks for O2 and never sends a create for O1 after that, and once a create of O1 is queued or sent it does not let the customer change the choice. Team 19 (Squad 10) states that its Customer Portal can apply the rule by design and has not confirmed the implementation (message 74). Squad 4 has not answered this point separately.
8. **Settled on the review of PR #16 (16 and 17 December 2026).** Squad 4 (`lucietran03`) and Team 19 (`Vinhle1710`) agree with the two cases of section 3: an ordinary quote only when no earlier payment attempt is confirmed, and `PREVIOUS_SESSION_NOT_CLOSED` while the earlier state is unknown.
9. **Added on 17 December 2026 after the approvals of `9e1aeb9`, proposed by Team 17 and not yet confirmed.** (a) The requester marks the earlier order as replaced also when the customer moves to another owner (section 3; for Team 18 and Team 19). (b) After `REFUND_FAILED` the operator of the owner returns the money outside the contract (section 6; for every owner). (c) A create whose payment is pending or unknown gets a bare `BOOKING_NOT_FOUND` after the deadline, also from an owner that otherwise closes the key (section 4; for every owner and requester).

## 11. Alternatives considered

| Point | Rejected option | Why |
|---|---|---|
| Who collects | `PARTNER_COLLECTED`, the requester captures and the PMS keeps a settlement record (`DUE`) | The payment would cross squads and needs settlement. Removed by PR #14 |
| Money held | `CAPTURED_HELD` and `BOOKING_NOT_CREATED` | The owner holds the money only on its own page and refunds it; no held state crosses the PMS |
| Trust | Believe the return of the customer or a webhook alone | A return does not prove payment, and a webhook can be lost. The owner asks the gateway (section 4) |
| A late create | Refund at once when a create is late | A create may be running. R4 makes a refund and a create exclude each other |
| A gateway timeout | Refuse with "not paid" after a timeout | A timeout does not prove that the customer did not pay. The result stays unknown and Booking Relay reconciles (section 4) |
| Cancellation | The requester applies the policy | The owner wrote the policy and holds the money, so the owner decides (section 7) |
| Failed binding | Refund the payment that a create names although the binding fails | The create may carry the session of another order, and a refund would move the money of an order that did nothing wrong |
| Replacement claim | Release it only when the owner refuses the claiming request | Booking Relay can refuse a request that the owner never sees, and the claim would block every later order |
| No record of the earlier order | Always treat it as an ordinary quote | An owner that has just restarted may not yet see a session that can still be paid, and a second payable session would follow |
| Order numbers | Keep the `orderId` when a quote is replaced | `orderId` is new for each quote, with `replacesOrderId`, so a session belongs to exactly one order |
| Replacement session | Close the earlier session if the gateway allows it, and refund a payment that still arrives | A stale link can take a second payment while the replacement is open, and a pending payment would be offered a new session. Squad 10's Customer Portal asked for one payable session per order (review of PR #16) |
| Pending payment | `PAYMENT_NOT_COMPLETED` for every capture that is not `COMPLETED` | A pending capture can complete after the quote expired. The result is unknown, not unpaid |
| Refund result | `REFUNDED` is final | Stripe documents a refund that succeeds and fails minutes later. The customer would be told "refunded" for money that never arrived. The cost is one more state change for the requester, which already keeps the highest `version` |
| Refund result | Report `REFUND_FAILED` when one lookup finds no refund after 24 hours | An empty lookup does not prove that no refund exists. A wrong `FAILED` could be followed by a second refund |
| `createUnresolved` | Send it to every owner and make every owner refund in full because of it | An owner of Squad 4 cannot tell from a flag whether the guest has checked in. Squad 4 judges by policy and `requestedAt` |

## 🔗 Liên kết kiến thức
- [[technical-documents/pms-contract/00-index|PMS Contract]]
- [[technical-documents/pms-contract/02-booking-operations|PMS contract, part 2: booking operations]]
- [[technical-documents/pms-contract/03-provider-portal-operations|PMS contract, part 3: Provider Portal operations]]
- [[design-rationales/01-pms-plan|PMS Plan, section 7]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/16-team-18-questions|Message 16]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/20-team-18-answers|Message 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Message 24]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/28-team-18-answers|Message 28]]
