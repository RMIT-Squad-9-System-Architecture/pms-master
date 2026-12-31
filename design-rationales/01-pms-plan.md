---
tags: [design-rationale, pms, kafka, milestone-1]
aliases: [PMS Plan, Kế hoạch PMS, PMS plan Squad 9 and Squad 10]
status: proposed
created: 2026-11-25
---
# PMS plan, Squad 9 and Squad 10 (draft 0.1)

> [!abstract] Summary
> Squad 9's proposal for the shared Property Management System (PMS): what the PMS stores, its operations and Kafka topics, which team of which squad builds which part, who hosts Machine 5, how a room of the other squad is paid for, and the mock used when a squad is late. Team 17 (Provider Portal) proposed it on 25 November 2026, Team 18 (Customer Portal) accepted it with three conditions in sections 4, 5 and 7, and Team 17 confirmed those conditions on 29 November 2026, so both teams of Squad 9 accept PM1 to PM13. Every point stays **Proposed by Squad 9** until Squad 10 (Teams 19 and 20) confirms it. On 10 December 2026 Squad 9 proposed PM14 to PM17, which add Squad 4 with its Provider Portal only (section 13); Team 17 wrote them, Team 18 reviewed them on PR #12 of this repository, Team 19 of Squad 10 asked for changes there on 11 December, Squad 4 confirmed them at design level on 17 December 2026, and Team 20 has not reviewed them. Sections 1 to 12 are written for Squad 9 and Squad 10, and section 13 says what changes for Squad 4.

**Điều hướng:** ⬆ [[design-rationales/00-index|Design Rationales]] · [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]] · [[AGENTS|Project Rules]]

## 1. Sources

| Source | Text |
|---|---|
| Common Requirements, section 1 | "a shared Property Management System (PMS) to store accommodations available for booking by all joined RoomScanner from different squad(s)" |
| Both SRSs, section 1 | "every room published for cross-platform sharing becomes visible and bookable on both platforms, with associated customer ratings and reviews available across the partnered platforms. Accommodation providers enable this access through their annual PMS subscription." |
| BE-U09 | "Communicate with other ecosystems through the Property Management System using a message broker such as Kafka." |
| DEP-U04 | "Use Machine 4 for Kafka, the API Gateway, and Service Discovery together. The two teams may share this machine." |
| DEP-U05 | "Use Machine 5 for the Property Management System and, where applicable, its supporting database and/or cache. The two teams and partner squad(s) must share this machine." |
| PP SRS, section 2.9 | "The two integrating squads agree PMS fields, identifiers, authorized operations and implementation responsibility in their contract; shared technical integration requirements still apply." |
| Lecturer, Project Discussion thread 3, 23 November 2026, 16:51 | "It is compulsory to have all 4 teams in the 2 squads contribute to the development of the PMS." "The team that develops the feature will earn the grade." "you need to develop review the PMS requirements and draft a plan first, then we can discuss your solution, but I will not give the answer." |
| Lecturer, Project Discussion thread 5, 25 November 2026, 21:57 | "The 200 USD year is the fee an accommodation provider pays to have their rooms accessible to any platform participating in the PMS. It is different from the 100 USD subscription of a Customer. Therefore, as you said, the customer subscription does not affect their access right to rooms in the PMS, only when an accommodation provider's subscription ends, their rooms are no longer accessible to all platforms joining the PMS." |
| Lecturer, Project Discussion thread 6, 25 November 2026, 22:33, answering a student of another squad | "PMS is a mandatory features for Ultimo, that's why it is an "advanced requirements"" |
| Lecturer, Project Discussion thread 8, 26 November 2026, 13:49, on holding a room before payment | "You have found the hidden flow in this feature, indeed, you need to find a way to reserve the room while booking (depending on your business model)." On paying first and refunding when the room is gone: "This is also an option, and it has tradeoffs as well ;) either way is acceptable, but note that some banking services would refund the money into the customer's bank account after a day or a few hours." |
| Lecturer, Project Discussion thread 18, 8 December 2026 | "if CP of Squad 1 does not join the PMS. Then PP of Squad 1 can still provide the list of rooms and process the booking requests from Squad 2. Squad 2 CP will be required to display the providers and accommodations from the PP of Squad 1." "Using a Mock System does not demonstrate the exceptional collaboration skills of your team. Mock system is a Simplex integration requirement applied to other Simplex to Ultimo features, not the PMS." "This mean, to get the full grade, the ratings and reviews must be displayed to the customers of another platform as well." |

The full PMS answers of the lecturer (threads 3, 5, 6 and 18) are in [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]]. Thread 8 is about the booking flow inside a squad, and section 7 applies it to partner bookings. Squad 9 sells rooms in Vietnam and Thailand (South-eastern Asia). Squad 10 sells rooms in Korea and Japan (Eastern Asia).

## 2. Status

| Squad | Team | Position | Date |
|---|---|---|---|
| Squad 9 | Team 17, Provider Portal | Proposed PM1 to PM13 | 2026-11-25 |
| Squad 9 | Team 18, Customer Portal | Accepted PM1 to PM13, with three conditions in sections 4, 5 and 7 | 2026-11-25 |
| Squad 9 | Team 17, Provider Portal | Confirmed Team 18's three conditions in its review of this plan, quoted on PR #3 of this repository | 2026-11-29 |
| Squad 10 | Teams 19 and 20 | This plan is not reviewed yet. The search part of the PMS contract is merged in this repository as a proposal on 30/11 (draft 0.1 in PR #5, draft 0.2 in PR #7). `ncpz` and `Vinhle1710` reviewed it, Group 20 (`Quang6574`) agreed to its open points 1, 2, 4 and 5 as an initial answer, and Group 19 (`ncpz`) confirmed its open point 3 and the `ALL` rule of open point 6 on 30/11. Squad 10 has not signed off the whole part. The booking part (PR #6) is under Squad 10's review: on 30/11 Group 19 (`ncpz`) accepted its refund wording for M1 at f52baf3, and full sign-off is still open | 2026-11-30 |
| Squad 9 | Team 17, Provider Portal | Proposes PM14 to PM17, which add Squad 4 (section 13). Team 20 and Squad 4 have not reviewed them | 2026-12-10 |
| Squad 9 | Team 18, Customer Portal | Reviewed PM14 to PM17 on PR #12 of this repository: agreed the five points it was asked about (no `keyClosed` from Squad 4 accepted for M2) and asked for changes, which section 13 now carries | 2026-12-10 |
| Squad 4 | Provider Portal | Answered Squad 9's questions about joining. The answers are not an agreement | 2026-12-10 |
| Squad 10 | Team 19, Customer Portal | `Vinhle1710` reviewed PM14 to PM17 on PR #12 of this repository: agrees that Squad 4 takes part with its Provider Portal only and that ratings and reviews are shared, and asked for changes, which sections 7 and 13 and the contract now carry. Not a sign-off for Team 20 or Squad 4 | 2026-12-11 |
| Squad 10 | Team 19, Customer Portal | `s4045608` agreed to Team 18's message 31 on ratings (message 32): each Customer Portal keeps and calculates its own customers' reviews, review texts pass through the PMS without being stored, and the 10-minute, 24-hour and missing-source rules. On 18 December 2026 `s4045608` approved part 5 at `c88cf4a` (PR #19 of this repository) | 2026-12-15 |
| Squad 4 | Provider Portal | `lucietran03` on PR #16 of this repository: confirms PM14 to PM17 at design level, with `keyClosed` on a cancellation before the create and on a definitive refusal of a create, and agrees, at design level and at `9e1aeb9`, the seven shared points it was asked about and part 3, section 16. Broker readiness and live tests are still to do | 2026-12-17 |

PM1 to PM13 are the points of Team 17's proposal. K numbers are decisions in Team 18's Decisions Log. A point becomes **Agreed** only when Squad 10 confirms it ([[AGENTS|Project Rules]], section 3).

## 3. What the PMS stores (PM6, PM7, PM8)

| Data | Source | Kept until |
|---|---|---|
| Shared listings, static data only: room ID, name, type, description, city, address, public image URLs, amenities, base price in USD, total number of rooms, `squadCode`, `listingVersion`, and the provider's `subscriptionValidTo` (section 8), which Listing Search filters on and never returns | The Provider Portal of the owning squad, only for providers whose PMS subscription is active (PP-PMS-S02) | The room is withdrawn or the subscription ends |
| Latest rating summary of each shared provider from each Customer Portal in the PMS. Review texts are passed on and not stored | The Customer Portal of the customers who wrote the reviews, which answers the PMS directly (PM8, CP K57; contract part 5) | Replaced by a newer answer, and used for at most 24 hours |
| Booking routing records: PMS booking reference, owning squad, requesting squad, status, `providerId`, `total` and `currency`, and the booking outcomes that Booking Relay published, without their free text (`reason`, `booking.cancellationReason`) | The PMS, Booking Relay | While the booking is open, then in an archive table; never deleted |

- Availability and the final price never come from the copy: every quote goes to the owning Provider Portal (PM6). A customer may therefore learn that a room is full only at the quote step, or, if the last room goes while they pay, when the booking reaches the owning Provider Portal (section 7).
- A booking carries only `fullName`, `email`, `phone`, `countryCode`, guest counts and dates (PM7). The routing record keeps references, status, the amounts and the published outcomes without their free text, and the customer fields go on to the owning Provider Portal. Booking Relay stores each outcome before it publishes it, so that an operator can publish it again with the same `outcomeId` when the requesting squad reports that it has lost it, and it keeps `reason` and `booking.cancellationReason` null because free text may name the customer (Team 17 D18-15 on PR #6, agreed by Team 18 there, 30 November 2026). Booking Relay keeps the customer fields of a create only while it may still have to resend that create (section 5), and erases them once the final result is known (Team 17, 29 November 2026, booking part on PR #6, section 12, point 6).
- A routing record moves to an archive table when its booking ends: after the check-out date, or when the booking is rejected or cancelled. It is never deleted, because it holds no customer personal data. Both SRSs keep business records the same way: PP-ROOM-M02 asks for records "archived from the active workflow while preserving authoritative data and references".
- The PMS never receives passwords, passports, birthdays, card data, PayPal accounts or Premium discounts.

## 4. Who builds what (PM3)

| Part | Built by |
|---|---|
| PMS module **Listing Publication**: receives publish and withdraw requests and keeps the copy of shared listings | Squad 10, Provider Portal team |
| PMS module **Listing Search**: answers searches over the copy | Squad 9, Team 18 (Customer Portal) |
| PMS module **Booking Relay**: forwards quotes, bookings and cancellations to the owning Provider Portal and returns the outcomes | Squad 9, Team 17 (Provider Portal) |
| PMS module **Rating Sharing**: asks each Customer Portal for the summaries and reviews of its own customers, keeps the latest summaries and passes the reviews on | Squad 10, Customer Portal team |
| Connector in each Customer Portal: search, booking, ratings | Each Customer Portal team |
| Publisher in each Provider Portal: rooms, subscription check, booking decisions | Each Provider Portal team |
| Mock of the other squad's portals, for tests and the demo | Each squad |

**Fallback.** If a Squad 10 module is not ready, Squad 9 adds a minimal version of it to its mock, so that Squad 9 can still show the integration. Team 17 builds the minimal Listing Publication and Team 18 the minimal Rating Sharing; both teams confirmed this split.

## 5. Kafka and topics (PM4, PM5)

**Brokers.** The PMS is a client of the Kafka broker on Machine 4 of each squad (DEP-U04). The services of a squad connect only to their own broker, and the `pms.*` topics that they send or receive live on that broker. The PMS carries messages between the two brokers.

```mermaid
flowchart LR
    subgraph S9["Squad 9, Vietnam and Thailand"]
        CP9["Customer Portal<br/>Team 18"]
        PP9["Provider Portal<br/>Team 17"]
        K9[("Kafka<br/>Machine 4")]
    end
    subgraph M5["Machine 5, hosted by Squad 9"]
        PMS["PMS modular monolith<br/>Listing Publication, Listing Search,<br/>Booking Relay, Rating Sharing"]
        DB[("PMS PostgreSQL")]
    end
    subgraph S10["Squad 10, Korea and Japan"]
        CP10["Customer Portal"]
        PP10["Provider Portal"]
        K10[("Kafka<br/>Machine 4")]
    end
    CP9 --- K9
    PP9 --- K9
    K9 --- PMS
    PMS --- DB
    PMS --- K10
    CP10 --- K10
    PP10 --- K10
```

**Access (Team 18 condition, confirmed by Team 17).** On each broker the PMS has its own SASL/SCRAM user. Its topic ACLs cover only `pms.*` topics, never the squad's `rs.*`, `cp.*` or `pp.*` topics, and the broker accepts that user only from Machine 5's address. The Squad 9 contract has the same rule for its own services: each connects to Kafka with its own SASL/SCRAM user over TLS, with topic ACLs (`00-conventions.md`, section 3). Squad 9's broker listens on `SASL_SSL` port 9093 with a certificate signed by Team 17's internal CA (Team 18 K78), so the PMS keeps that CA in its truststore. How the PMS connects to Squad 10's broker is open point 3 in section 10.

**Messages.** Request and response topics are named `pms.<domain>.<action>.request` and `.response`, and a one-way event uses one topic. Every message reuses the envelope of the squad contracts and adds `squadCode`. The `correlationId` stays the same across both hops (PM4).

**Timing (PM5).** A requester waits 10 seconds for each attempt and makes at most four attempts, as in the squad contract (`00-conventions.md`, section 8.3). To fit inside one attempt, the PMS waits 3 seconds for the owning Provider Portal and resends once after 1 second, 7 seconds in total. After the last attempt a quote goes to `<topic>.dlt`; a booking or a cancellation whose result is still unknown goes to reconciliation instead (next paragraph). The receptionist's decision is outside this window and arrives later as an outcome.

**Booking whose result is unknown (Team 17 PQ-55, Team 18 K81 to K85 and K88).** The owning Provider Portal may create a booking just before the deadline while its answer is lost, or the PMS may restart before the answer arrives. A timeout is never a cancellation, and the squad that collected the payment refunds only on a failure or a cancellation.
- After the 7 seconds the PMS answers `pms.booking.create` with status `OK` and the booking state `OUTCOME_UNKNOWN`. It is not an error, so the requester stops resending. This answer and every later `pms.booking.outcome` carry the requester's `orderId` and the PMS booking reference (`pmsBookingId`).
- The PMS resends `pms.reservation.create` with the same idempotency key every minute for 30 minutes, then about every 10 minutes, until the result is definitive (next bullet). Every resend keeps the original `deadlineAt`. The first of these resends comes about 1 minute after the create, when `deadlineAt` and the tolerance for clock skew have passed, so a resend cannot create a booking at an owning Provider Portal whose clock is within the tolerance. The owning Provider Portal returns the stored result, or `BOOKING_NOT_FOUND` if it holds no booking for the key. On this Provider Portal leg the key is `pmsBookingId`; the Customer Portal leg uses the same code with the key `orderId` (booking part on PR #6, section 7). Cancellations are reconciled the same way. There is no status lookup topic: the requester waits for `pms.booking.outcome`, which keeps messages for at least 7 days on each squad's broker (Team 17 D18-15, Team 18 K89).
- `BOOKING_NOT_FOUND` ends a create only when the owning Provider Portal guarantees that no delayed or already-running create can still commit for the key (Team 18 K90, agreed by Team 17 as D18-18 on PR #6, 30 November 2026). Squad 9's Provider Portal gives that guarantee, because it commits a closed record for the key before it answers (Team 17 D18-14). The exception is a create whose payment is pending or unknown, or paid and not yet refunded, which gets a bare reply ([[technical-documents/pms-contract/04-payment-operations|part 4]], section 4). Squad 10's Provider Portal stores no closed record, so for M1 its `BOOKING_NOT_FOUND` is bare (`Quang6574` on PR #11, 1 December 2026; booking part on PR #6, section 7). A clock within the tolerance limits when a new attempt can still create, but it does not make a bare reply definitive (`ncpz` on PR #6, 1 December 2026). After a bare `BOOKING_NOT_FOUND` from Squad 10's Provider Portal, the result therefore stays `OUTCOME_UNKNOWN`: the PMS keeps resending, and the requester keeps the order pending without a refund until it gets a definitive result, such as `CREATED`, or `CANCELLED` when the customer cancels. Group 19 (`ncpz`) accepted this as the Milestone 1 baseline on PR #6.
- Every create ends with exactly one `CREATE_RESOLVED` outcome on `pms.booking.outcome`, also when the PMS answered the create in time (Team 18 K88, agreed by Team 17 on PR #6). The requester applies the first definitive create result it reads, whether it comes in the answer or the outcome, and ignores a later one. `OUTCOME_UNKNOWN` leaves the result pending, so a requester whose answer was `OUTCOME_UNKNOWN` still applies the later `CREATE_RESOLVED` (booking part on PR #6, section 7). The result is `CREATED` or `FAILED`. `FAILED` means that the owning Provider Portal holds no booking for the order and never will, and `failureCode` says why: a rejection code (a rejection that answers a resend of a create that the PMS already forwarded, or that the PMS reads after it has sent a resend, because a response does not say which attempt it answers, counts only with `keyClosed` `true`; booking part on PR #6, section 7, and part 3 on PR #11, section 3), `NOT_CREATED` (`BOOKING_NOT_FOUND` to a resend of the create, after the deadline, from an owner that gives the guarantee of the previous bullet), `DEADLINE_EXPIRED` (attempt 4 was past its forwarding window before any attempt was forwarded) or `CANCELLED` (the customer's cancellation ended the create before any booking was made: it came before the create was forwarded, or the owning Provider Portal answered it with `BOOKING_NOT_FOUND` and `keyClosed` `true` while the create was still unresolved; booking part on PR #6, section 7, and part 3 on PR #11, section 9).
- While the result is unknown, the customer may cancel by key with `pms.booking.cancel`. The owning Provider Portal records the cancelled key, so a late create makes no booking. The Customer Portal never cancels by itself.
- These rules go into the Booking part of the PMS contract (Team 18) and the Provider Portals part (Team 17).
- Every attempt has two time limits, both counted from the `sentAt` of the attempt the PMS handles (Team 18 K91, agreed by Team 17 as D18-17 on PR #6, 30 November 2026). The PMS forwards one attempt, and only while it is within 10 seconds of its `sentAt` (the forwarding window); it does not answer an attempt that is past that window, and later attempts with the same `correlationId` get the current result. The `deadlineAt` (UTC) that the PMS passes unchanged to the owning Provider Portal is that `sentAt` plus 30 seconds, and the owning Provider Portal creates nothing after `deadlineAt`, with 5 seconds of tolerance for clock skew. An owner whose clock is within the tolerance therefore creates nothing later than 35 seconds after `sentAt`; an owner whose clock is outside it may create later. Customer Portals make at most four attempts, and every machine synchronises its clock over NTP. The requester's timing does not change. Time alone never makes a forwarded create fail: the PMS sends `FAILED` only on a definitive result from the owning Provider Portal, or when it can prove that it never forwarded the create (its own rejection, `DEADLINE_EXPIRED`, or `CANCELLED` before forwarding). The longer owner deadline does not delay a definitive result, because the first resend in reconciliation comes about 1 minute after the create, when the 35 seconds have passed. No time limit ends a forwarded create by itself, whatever the owner's clock: a bare `BOOKING_NOT_FOUND` from Squad 10's Provider Portal leaves the result `OUTCOME_UNKNOWN`. Squad 10's Provider Portal asked for a looser limit on this leg than the earlier 10 and 2 seconds (`Quang6574` on PR #6, 30 November 2026), and Group 20 confirmed 30 and 5 seconds for it on PR #6 on 1 December 2026, so the owner deadline is the same for both squads' Provider Portals. This does not make a bare `BOOKING_NOT_FOUND` from Squad 10's Provider Portal definitive: the requester keeps the order pending without a refund (`ncpz` on PR #6, 1 December 2026).

**Operations and topics.** Names are provisional; the PMS contract fixes them. Every row is a request and response pair unless it says one-way.

| Operation | From | To | Topics | Squad 9 container | PMS contract part |
|---|---|---|---|---|---|
| Publish or withdraw a shared room | Provider Portal | PMS, Listing Publication | `pms.listing.publish`, `pms.listing.withdraw` | Provider Portal (Team 17) | Provider Portals (Team 17) |
| List the other squad's cities, search its providers and their rooms | Customer Portal | PMS, Listing Search | `pms.search.cities`, `pms.search.providers`, `pms.search.rooms` | Search Service (Team 18) | Search (Team 18), PR #5 |
| Quote, book or cancel a room of the other squad | Customer Portal | PMS, Booking Relay | `pms.booking.quote`, `pms.booking.create`, `pms.booking.cancel` | Order Service (Team 18) | Booking (Team 18), PR #6, PMS-API-06 to PMS-API-08 |
| Booking outcome for the customer (`BOOKING_CONFIRMED`, `BOOKING_CANCELLED`, `CREATE_RESOLVED`, and from part 4 `FUNDS_UPDATED` and `CANCELLATION_REFUSED`), one-way | PMS, Booking Relay | Customer Portal | `pms.booking.outcome` | Order Service (Team 18) | Booking (Team 18), PR #6, PMS-API-09 |
| Forward a quote, booking or cancellation to the owning squad | PMS, Booking Relay | Provider Portal | `pms.reservation.quote`, `pms.reservation.create`, `pms.reservation.cancel` | Provider Portal (Team 17) | Provider Portals (Team 17) |
| Receptionist decision, one-way | Provider Portal | PMS, Booking Relay | `pms.reservation.outcome` | Provider Portal (Team 17) | Provider Portals (Team 17) |
| Refund result of the owner, one-way | Provider Portal | PMS, Booking Relay | `pms.reservation.payment.outcome` | Provider Portal (Team 17) | Payment (Team 17), part 4 |
| Rating summaries and reviews that a squad's own customers wrote | PMS, Rating Sharing | Customer Portal | `pms.rating.summaries`, `pms.rating.reviews` | Review Service (Team 18) | Ratings (Team 18), part 5, PMS-API-17 and PMS-API-18 |
| Rating summaries and reviews that customers of the other squad wrote | Customer Portal | PMS, Rating Sharing | `pms.rating.partner-summaries`, `pms.rating.partner-reviews` | Review Service (Team 18) | Ratings (Team 18), part 5, PMS-API-19 and PMS-API-20 |
| Rating summaries from the partner platforms, on request | PMS, Rating Sharing | Provider Portal | `pms.rating.request` and `pms.rating.response` | Provider Portal (Team 17) | Provider Portals (Team 17) |

The search and rating topics mirror `rs.search.providers`, `rs.search.rooms`, `rs.rating.summaries` and `rs.rating.reviews` of the Squad 9 contract, so each Customer Portal can reuse its request and response types.

**Searches without dates (Team 18 K70).** The copy has no availability (section 3), so Listing Search answers without dates. A Customer Portal sends `pms.search.*` requests without `checkIn`, `checkOut` and `rooms`, and the PMS ignores them if they are sent. In the answer, `availableQuantity` is the listing's total number of rooms and prices are the base price, which is how the Squad 9 contract answers a search without dates: "the listed quantity when no dates are given". Squad 9's Customer Portal shows "Availability is checked when you book" next to partner results. The real check is the quote, which goes to the owning Provider Portal (PM6) before the customer pays. Example: a Squad 9 customer searching Tokyo for 24 to 27 December sees "10 Double rooms, from 120 USD a night"; if 9 of them are booked for those nights, the quote for 2 rooms fails and nothing has been paid.

## 6. Hosting (PM1, PM2)

- Squad 9 hosts Machine 5 (DEP-U05). The PMS runs there as one modular monolith with one PostgreSQL database.
- Machine 5 must reach the Kafka broker of both squads (section 5). How the two squads open their networks to each other is an open point (section 10).

## 7. Paying for a room of the other squad (PP PQ-13, PM13)

- Every booking through the PMS is `OWNER_COLLECTED`: the owner of the room collects the money for its own room. The payment flow is defined in [[technical-documents/pms-contract/04-payment-operations|part 4 (payment) of the contract]]. Bullets 3 to 5 of this section, and the rows of sections 11 and 12 on who collects and refunds, describe the earlier flow; part 4 replaces them. Bullet 2 (`OWNER_COLLECTED`) and the last bullet (no settlement record) describe the current flow.
- The owning squad's Provider Portal records the booking with the payment mode `OWNER_COLLECTED`. The value is defined in the PMS contract, not in the squad contracts.
- When the owning squad rejects or cancels the booking, the squad that collected the payment refunds its own capture. In Squad 9 this is the Customer Portal's Order Service (Team 18 condition, confirmed by Team 17, which closes Team 17's PQ-41). It is an exception to the Squad 9 contract, where the Provider Portal owns escrow release and refund, and Team 18 added it to that contract in its version 1.0.0 (PR #3 of the Squad 9 contract).
- The quote holds no room, as inside Squad 9 (Team 18 K67). The customer pays first, and the owning Provider Portal checks the rooms when the booking arrives. If the last room has gone in the meantime, it answers `NOT_ENOUGH_ROOMS`, and the squad that collected the payment refunds it. A quote that expires while the booking is on its way is still accepted if the payment was captured before `expiresAt`: the booking carries `payment.capturedAt` (booking part on PR #6, section 7), which Team 17 agreed on 29 November 2026 to carry to the owning Provider Portal. The lecturer accepts this flow as well as a short hold, with the warning that the bank may take "a day or a few hours" to return the money (thread 8, section 1).
- Cancellation follows the rules of the squad that collected the payment (PQ-13).
- The PMS never carries PayPal accounts (PM6), so it moves no money and keeps no settlement record.

Sources of this decision (2026-12-15): messages 16 (13 December 2026, Team 17 to Team 18), 20 (13 December 2026, Team 18 to Team 17), 24 (14 December 2026, Team 17 to Team 18), 28 (14 December 2026, Team 18 to Team 17) and 29 (14 December 2026, Team 19 to Team 17) in `technical-documents/external-systems/`. They replace Team 18 K63 as the basis of the refund.

**Payment rules proposed by Team 17 on 17 December 2026** (part 4, open point 9)

| Rule | Why | Alternative not taken | Cost |
|---|---|---|---|
| A requester takes one durable decision for each earlier order, `REPLACED` or `CREATE_QUEUED`, once and atomically, also when the customer moves to another owner | The return of the customer, the job and the switch can otherwise all read "not replaced" and act | Check "not replaced" on each path: two paths can both pass, and one journey is booked twice | The customer may pay twice and wait for the refund of the old payment |
| After `REFUND_FAILED` the operator of the owner returns the money, and the owner records it as a `REFUNDED` with a higher `version` | The customer otherwise has no booking and no money, the requester shows "failed" for ever and the create stays unresolved | Leave the manual return outside the contract | The operator has manual work, and one more transition of a refund |
| While a payment is pending, unknown, or paid and not yet refunded, a create after the deadline gets a bare `BOOKING_NOT_FOUND` from every owner | A `keyClosed` reply ends the order as failed before the money is back (Team 19's refund gate) | `keyClosed` at once, with the refund reported later | The order stays `OUTCOME_UNKNOWN` until the refund is `REFUNDED`, which needs the manual completion when a refund fails |

Quality attributes: the three rules protect data integrity (one journey is not paid and booked twice by mistake, and no order ends as failed while its payment is still open) and recoverability (someone is named to return money after a failed refund). The price is a longer `OUTCOME_UNKNOWN` and manual work for the operator of an owner.

Design review as of 18 December 2026. Team 18 (Squad 9) and Team 19 (Squad 10) approved `9862f9f` for their Customer Portals. Team 20 (Squad 10) accepted the full proposal in a comment on PR #16. Squad 4 approved its Provider Portal design at `df61a6c`. The joint integration run covers operator-recorded manual refunds. [Team 18 review](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#pullrequestreview-6408831217) · [Team 19 review](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#pullrequestreview-6407059103) · [Team 20 confirmation](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#issuecomment-7837094905) · [Squad 4 approval](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#pullrequestreview-6404565828)

**Customer Portal clarifications proposed by Team 17 on 18 December 2026.** Team 19's review found that storing `CREATE_QUEUED` on its own could leave a paid order without a dispatchable command after a crash, and that a delayed `OK` could expose a second payment unintentionally. Recording the create command with the decision keeps the order recoverable at the cost of durable queue storage. Requiring explicit consent for the separate stay adds a confirmation step and protects against unintended payments after reload or replay. Both rules use the existing quote and create messages. The Provider Portals of Squads 9, 10 and 4 take part in the joint integration run. [Team 19's change request](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#pullrequestreview-6406850783) · [[technical-documents/pms-contract/04-payment-operations#3. Quote (PMS-API-06 and PMS-API-12)|Part 4, section 3]]

## 8. Subscription and cities (PM9 to PM12)

- Each Provider Portal collects the $200 annual PMS subscription of its own providers (PM9, PP-PMS-S01). The lecturer confirmed on 25 November 2026 that this is "the fee an accommodation provider pays to have their rooms accessible to any platform participating in the PMS", separate from the customer's 100 USD subscription (thread 5, section 1).
- Each listing carries `subscriptionValidTo`, the last day of the provider's subscription as an ISO-8601 date read in the time zone of the listing's branch, so sharing ends at 00:00 local time on the next day (search part on PR #5, sections 3 and 10, after Squad 10's review of 29 November 2026). From that moment Listing Search leaves the listing out, and Booking Relay refuses quotes and bookings with `ROOM_NOT_FOUND`, even if the job that withdraws such rooms every minute has not run yet (PM10). The same answer confirms this: when the subscription ends, the provider's rooms "are no longer accessible to all platforms joining the PMS".
- When a subscription ends, new cross-platform bookings are blocked, and pending and approved bookings continue until they finish. Benefits are judged when the booking is created (PM11). The lecturer's answer covers access to the rooms, not bookings made before the subscription ended, so this part alone is Squad 9's reading of PP-PMS-S02 ("Permit the agreed cross-platform customer/room operations only while the premium membership is active"). The question for the lecturer is narrowed to it (section 12).
- `cityCode` follows `^[A-Z]{2}-[A-Z]{3}$` in both squads, for example `VN-HAN`, `KR-SEL` and `JP-TYO`, and every listing also carries the city's `name`, `countryCode` and `timeZone` (PM12). Squad 9's twelve cities are listed in its squad contract.

## 9. Mock when a squad is late

The lecturer wrote on 23 November 2026: "Every squad has the option to build a mock application for simulating your partner squad system. In case the partner team cannot finish the integration on time, you should build that mock application to prove your system can send/receive data to/from your squad application, but the integration is not finished. In this case, your team will earn the point. However, if you have no mock application to demo the integration, you will get partial points on that feature."

Each squad builds a mock of the other squad's portals that answers PMS messages with fixed data. Squad 9's mock also carries the fallback modules of section 4.

The lecturer's later answer changes what a mock is worth for the PMS. Project Discussion thread 18, 8 December 2026: "Using a Mock System does not demonstrate the exceptional collaboration skills of your team. Mock system is a Simplex integration requirement applied to other Simplex to Ultimo features, not the PMS." A mock is therefore a tool for tests and a fallback for the demo only: it does not stand in for the integration with another squad, and no point for the PMS is expected from it.

## 10. Open points for the meeting with Squad 10

1. Squad 10 confirms or changes each point of sections 3 to 9.
2. Which Squad 10 team builds Listing Publication and which builds Rating Sharing (section 4).
3. Network access between the squads for Machine 5 and the two brokers: an IP allowlist with authentication, VPC peering or a VPN. Squad 10 also says how the PMS connects to its broker: the protocol and port, and which CA signs the broker's certificate, so that the PMS can trust it as it trusts Squad 9's (section 5).
4. Final topic names, and who creates each topic on each broker.
5. Squad 10's Customer Portal reads `availableQuantity` and the prices of PMS search answers as listed quantity and base price, not as availability for a stay (section 5, searches without dates). First answer, `ncpz` on PR #5, 29 November 2026: "CP will show catalogue quantities and base prices as indicative, never as confirmed availability or the final price." **Confirmed by Group 19** (`ncpz` on PR #5, 30 November 2026): "we'll treat catalogue counts and base prices as indicative. The owning PP quote confirms availability and the final amount before CP charges." Section 12 of the search part records the same answer as its open point 3.
6. Reviews written on one platform about the other squad's providers: where they are stored and how each portal shows them (PM8, and the rating summaries that the Provider Portal asks for). **Settled for every squad by Team 18 and Team 19 on 15 December 2026** (messages 31 and 32): the Customer Portal of the customer who wrote a review stores it and calculates its summary, and the other portal reads both through the PMS. The messages are proposed in [[technical-documents/pms-contract/05-rating-operations|part 5 of the contract]].
7. Dates. Squad 9 has written two parts of the PMS contract, each for review by a member of the other squad: the search part (PR #5, 28 November 2026) and the booking part (PR #6, 29 November 2026; Squad 10's review asked for by 23:59 on 30 November). The Provider Portals part (Team 17) followed on PR #11, the Payment part (Team 17) on PR #16, and the Ratings part (Team 18) on 17 December 2026 (part 5). The lecturer asked for a copy in each squad: "This will be another API contract that you develop with the other squad. Each of you keep a copy of your PMS contract in your repository."

## 11. Alternatives considered

| Point | Rejected option | Why |
|---|---|---|
| Who builds what | Split by squad: Squad 9 stores and searches, Squad 10 routes bookings | Each team's share is unclear, and the lecturer grades the team that develops the feature |
| Who builds what | Squad 9 builds the whole PMS | Against "all 4 teams in the 2 squads contribute" |
| Brokers | A separate broker on Machine 5 | DEP-U05 lists only the PMS and its database or cache, every service would connect to two brokers, and Machine 5 has 4 GB |
| Brokers | Squad 9's broker for both squads | Squad 9 would open its broker to another squad, and its failure would stop the PMS for both squads |
| Rooms | The PMS only forwards requests and keeps no copy | Partner rooms disappear whenever the owning squad is down |
| Rooms | Send the free rooms of every night | Many messages that are still late, while the quote asks the owning Provider Portal anyway |
| Ratings | The Provider Portal relays the Customer Portal's summary (Squad 9 contract draft 0.2.1) | Carries no individual reviews, and the Provider Portal would relay data it does not own |
| Payment | The owning squad collects | The customer would pay through another squad's gateway. Superseded: every booking is `OWNER_COLLECTED`. |
| Payment | Split the payment | Needs settlement between the squads inside the system. Superseded: every booking is `OWNER_COLLECTED` (earlier flow). |
| Room hold | The quote holds the room until `expiresAt` | Inside Squad 9 the quote holds nothing (Team 18 K67), so the owning Provider Portal would need a hold only for partner quotes, plus a rule against holding and abandoning rooms, which the lecturer asked about: "how many times can a customer clicking the Book button to reserve the room" (thread 8) |
| Routing records | Keep them one year, then delete them | No requirement gives a period, both SRSs archive business records instead, and the refund amounts that part 4 of the contract records for the owner would be lost |
| Search topics | One `pms.listing.search` topic | The Customer Portal would need a separate flow for partner rooms and could not reuse its request and response types |
| Expired subscription | Cancel every booking of the provider | Guests would lose their rooms through no fault of their own |

## 12. Risks and quality impact

| Risk | Quality | Mitigation |
|---|---|---|
| Squad 10 is late with its modules | Resilience of the demo | Fallback modules in Squad 9's mock (section 4) |
| Machine 5 must reach the brokers of both squads | Security | Own PMS user over TLS, ACLs on `pms.*` only, address restriction (section 5) |
| A customer sees that a room is full only at the quote step | Usability | Accepted: the owning Provider Portal decides, so no room is sold twice |
| A partner customer pays and the last room goes before the booking reaches the owning Provider Portal | Usability, Business | Automatic refund by the squad that collected the payment (section 7). The bank may take "a day or a few hours" (thread 8), and Squad 9 loses the PayPal fee on the refunded capture, about 4 USD per 100 USD booking (Team 18 K67) |
| The result of a partner booking stays unknown (lost answer, PMS restart) | Reliability | `OUTCOME_UNKNOWN`, reconciliation and cancellation by key (section 5). Booking Relay logs every resend, and a log-based alert fires when a key has waited more than 30 minutes (Team 17 D18-6). The alert policy belongs to the owner of project C, where Machine 5 runs (Team 18 K79) |
| A Customer Portal is down | Resilience | The PMS uses the latest copy of its rating summaries for at most 24 hours, then names the source as missing (contract part 5) |
| The 3-second wait for the Provider Portal is an estimate | Performance | Measure in Milestone 2 |
| The lecturer may read PP-PMS-S02 more strictly than PM11 for bookings made before the subscription ended | Requirements | Ask the lecturer for a confirmation that quotes his answer of 25 November (thread 5), which already settles access to the rooms (PM10) |

Each squad's broker carries only its own traffic, so a broker failure in one squad does not stop the other squad's use of the PMS. The PMS reuses the envelope and message types of the squad contracts, and each module has one owning team, which keeps the PMS maintainable by four teams.

## 13. Squad 4 joins with its Provider Portal

The lecturer allows Squad 4 to take part in the PMS with its Provider Portal only, so that customers of Squad 9 and Squad 10 can find and book Squad 4's rooms. Squad 9 reported this for Squad 4 on 10 December 2026. The general rule for taking part with one portal only is the lecturer's answer in Project Discussion thread 18 of 8 December 2026, recorded in [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]]: "if CP of Squad 1 does not join the PMS. Then PP of Squad 1 can still provide the list of rooms and process the booking requests from Squad 2. Squad 2 CP will be required to display the providers and accommodations from the PP of Squad 1." The thread does not name Squad 4. PM14 to PM17 are **Proposed by Squad 9**. A point becomes **Agreed** only when Squad 10 and Squad 4 confirm it.

### PM14. Participants and roles

| `squadCode` | Customer Portal in the PMS | Provider Portal in the PMS | Books rooms of other squads | Has rooms that other squads book |
|---|---|---|---|---|
| `SQUAD-9` | yes | yes | yes | yes |
| `SQUAD-10` | yes | yes | yes | yes |
| `SQUAD-4` | no | yes | no | yes |

- "Another squad" in this plan and in the PMS contract means any participating squad other than the one that asks.
- The PMS keeps one configuration per squad: `squadCode`, broker and roles.
- For a squad without a Customer Portal in the PMS, the PMS neither creates nor reads `pms.search.*`, `pms.booking.*`, `pms.rating.summaries` or `pms.rating.reviews` on that squad's broker.
- Squad 4 builds no PMS module. Section 4 does not change.
- Squad 4 sells rooms in France and Germany. Its cities appear through PMS-API-01 from its shared listings, with no message change.

### PM15. Ratings of a squad without a Customer Portal

No Customer Portal of Squad 4 answers Rating Sharing. For a provider of such a squad, as for every other provider (contract part 5, section 3.4), Rating Sharing combines the summaries that the Customer Portals of the other squads send about the reviews their own customers wrote (the same summaries that feed PMS-API-16):

| `RatingSummary` field | Value |
|---|---|
| `reviewCount` | Sum of `reviewCount` over the summaries received; null when none has arrived |
| `overallAverage` | Average of `overallAverage` weighted by `reviewCount`, one decimal, rounded half up; null when the sum is 0 or none has arrived |
| `asOf` | Oldest `asOf` of the summaries combined; null when none has arrived |
| `missingSources` | The squads whose Customer Portal has given no summary in the last 24 hours |

- Reviews follow the ratings: Rating Sharing passes on the reviews of each of those portals, so that a review written on Squad 9 or Squad 10 is shown on the other. The lecturer wrote in thread 18: "This mean, to get the full grade, the ratings and reviews must be displayed to the customers of another platform as well." Part 5 defines the order and the paging: each page comes from one portal, newest first.
- A provider of Squad 4 shows no rating until a customer of Squad 9 or Squad 10 has reviewed it. Ratings by Squad 4's own customers are not shown.
- The review is stored by the Customer Portal of the customer who wrote it. The same holds for reviews that customers of Squad 9 and Squad 10 write about each other's providers (section 10, point 6).
- [[technical-documents/pms-contract/05-rating-operations|Part 5]] defines the Customer Portal messages, the handling of missing summaries and the shared review fields. The Provider Portal receives per-source summaries through PMS-API-16, and the snapshot that it receives stays the aggregate only.
- Team 18 (Squad 9) proposed reserving "No reviews yet" for a source that explicitly returns zero reviews. Part 5 §3.3 gives each requested provider and source pair either a summary row or an entry in `missingSources`. The earlier fallback for an absent row could hide a source outage. Showing missing sources separately preserves the accuracy of the display during partial outages while keeping the PMS-API-16 payload compatible. Team 19 (Squad 10) approved part 5 at `c88cf4a`; confirmation from Squad 4's Provider Portal is still awaited. With part 5, part 3 §11 is no longer provisional and links to part 5 §§3.2–3.3 for summary refresh and retention. [Team 18's review of PR #16](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#issuecomment-7832840261)

### PM16. Broker access

The access rule of section 5 applies to Squad 4's broker without exception: SASL/SCRAM over TLS, a PMS user with ACLs on `pms.*` topics only, accepted only from Machine 5's address. Squad 4 tells Squad 9 the address, the port and the CA of its broker, and Squad 9 tells Squad 4 the address of Machine 5. Squad 4's broker runs today with SASL/PLAIN, without TLS or ACLs, so it has to change before the PMS connects. Until then Squad 9 tests Squad 4's side with a mock. The mock is a stopgap for tests only and does not stand in for the integration with Squad 4 (section 9). Squad 4's listings, and so its cities in France and Germany, are switched on only after Team 20, which builds Listing Publication, and Squad 4 have confirmed PM14 to PM17 and a live test over Squad 4's broker has passed.

### PM17. Bookings of Squad 4's rooms

The booking rules of the PMS contract do not change for Squad 4.

| Point | Rule | What Squad 4 asked for instead |
|---|---|---|
| Payment | Every booking is `OWNER_COLLECTED` (PM13): Squad 4's Provider Portal collects the money for its own rooms through a payment link that it creates. [[technical-documents/pms-contract/04-payment-operations|Part 4 (payment) of the contract]] defines the flow | Same as the rule: a payment link created by Squad 4's Provider Portal |
| Expired quote | Accepted when the customer paid at or before `expiresAt`. The owner verifies the payment time with its gateway, and `payment.capturedAt` is removed (part 4, sections 4 and 5) | Judged at the time Squad 4's Provider Portal processes the booking |
| Cancellation | The owning Provider Portal judges the cancellation by the policy shown in the quote. Part 4, section 7, defines it | Squad 4's own cancellation rules, which the quote policy carries |
| Guest data | The booking carries the fields of section 3 only; Squad 4 collects date of birth, nationality and address at check-in and keeps them optional | Those three fields in the booking |
| `keyClosed` | Squad 4 agreed to send `details.keyClosed` `true` on the answer to a cancellation recorded before the create, or after a final refusal of the create ([[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|messages 07]] and 12), see below. Squad 4 confirmed the flag on a definitive refusal of a create on PR #16 on 17 December 2026, not for a failed identity binding, an invalid request or an unresolved payment. A bare `BOOKING_NOT_FOUND` leaves the result `OUTCOME_UNKNOWN`, as for Squad 10 in M1 (section 5) | A read-only lookup by `pmsBookingId` instead of `keyClosed` |

Squad 4's Provider Portal creates nothing after `deadlineAt` plus the tolerance for clock skew, synchronises its clock over NTP and records a cancellation that arrives before the create.

That record alone is not what `keyClosed` stands for. The flag means that the closed record is committed before the answer and that no create with the same `pmsBookingId` can book, whether it arrives later or is already running (contract part 2, section 7; part 3, sections 8 and 9). Squad 4 agreed to send `details.keyClosed` `true` on its answer to such a cancellation when its Provider Portal has recorded it and blocks every create with the same key ([[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|Squad 4's answers]]): a customer who cancels an unknown booking (K84) then gets a refund. Without the guarantee for a key it leaves the flag out, the result stays `OUTCOME_UNKNOWN`, and the requester refunds nothing on a timeout or on a bare `BOOKING_NOT_FOUND`.

Example, and a test case for Squad 4: a create and the cancellation of the same `pmsBookingId` arrive at the same time. If the create is already running, Squad 4's Provider Portal answers the cancellation with `BOOKING_IN_PROGRESS` and changes nothing (part 3, section 9, D18-1), and Booking Relay sends the cancellation again. If it finds no create for the key, it writes the closed record under the same unique key that a create uses, commits it and then answers with the flag, so a create that arrives or tries to commit later books nothing. The test passes when every run ends with a booking that is then cancelled, or with no booking at all. A Provider Portal that cannot promise this leaves the flag out.

A create of a paid order whose result stays unknown is settled by part 4, section 5, for every Provider Portal: the owner refunds a payment that has no booking and closes the key, which ends the create. Team 18 agreed to close PR #13, which proposed a time limit, when that part is merged (message 28).

### Alternatives considered

| Point | Rejected option | Why |
|---|---|---|
| Ratings | `rating` null for providers of Squad 4 | `rating` is always present today, and Squad 4's rooms would never show a rating |
| Ratings | Squad 4's Provider Portal forwards the summaries of its Customer Portal | Rejected in section 11: no individual reviews, and the sender does not own the data |
| Ratings | Squad 4's Customer Portal answers `pms.rating.*` | Squad 4 takes part with its Provider Portal only |
| Broker access | SASL/PLAIN without TLS, with an address allowlist and field encryption | The password travels unencrypted |
| Broker access | Squad 4 connects to Squad 9's broker or to a broker on Machine 5 | Rejected in section 11 |
| Unknown result | A read-only lookup by `pmsBookingId` in place of `keyClosed`, as Squad 4 asked | A lookup that finds no booking does not stop a create that is still running, so on its own it cannot end an unknown booking |
| Payment | The requesting Customer Portal captures the money of Squad 4's room | The money would cross squads and need a settlement. Every booking is `OWNER_COLLECTED` (PM13), through the owner's payment link (part 4) |

### Open points for Squad 4

1. **Answered.** Squad 4 confirmed PM14 to PM17 at design level on PR #16 on 17 December 2026. Broker readiness and live integration tests are separate.
2. Squad 4 enables TLS, SASL/SCRAM and ACLs on its broker and gives its address, port and CA (PM16).
3. Squad 4's Provider Portal uses the envelope and the message types of the PMS contract, whatever its own squad contract uses.
4. Squad 4 estimates its load, so that Machine 5 can be sized (not measured yet).
5. **Answered.** Squad 4 sends `details.keyClosed` `true` on its answer to a cancellation that arrives before the create, with the guarantee for running and late creates (PM17). Its answers of 10 December 2026 said it had no closed record then; its later answers agree to the flag.
6. Squad 4's listings and quotes carry prices in USD, in the types of the PMS contract. It answered on 10 December 2026 that it can send prices in USD.

## 14. Error of a malformed withdrawal (PMS-API-11)

**Context.** Section 13 of [[technical-documents/pms-contract/03-provider-portal-operations|part 3]] gave `INVALID_LISTING` to PMS-API-10 only. The contract therefore named no code for a withdrawal with a missing or invalid field, or with a message key that is not the `roomId`. Listing Publication, as LP-01 and LP-02 build it, also answers `INVALID_LISTING` for a wrong `type`, `source` or `replyTo`, and section 13 did not say that either. Team 20 asked while it built Listing Publication ([pms-service PR #16](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/16), [question on the LP-02 card](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/28)).

**Proposal** (Team 20, agreed by Team 17 on 31 December 2026). PMS-API-11 answers `INVALID_LISTING` with `retryable` false, and `error.message` names the field. Team 17 added on the same day that section 13 also names the message key and the envelope fields `type`, `source` and `replyTo`, for PMS-API-10 and PMS-API-11, so that it says what Listing Publication does. A message without `type` is not a readable PMS message: the PMS moves it to the dead letter topic and sends no answer. Section 13 of part 3 now says so for the cases that get an answer.

### Alternatives considered

| Rejected option | Why |
|---|---|
| A new code, such as `INVALID_WITHDRAWAL` | A Provider Portal handles both refusals the same way: a defect to fix, not a message to resend. A second code adds nothing |
| `INVALID_REQUEST` | Section 13 gives it to the quote, create, cancellation and rating operations. Listing Publication already answers `INVALID_LISTING` on its other operation |
| No answer, only the dead letter topic | The requester would wait out its timeouts and resend a message that can never succeed |

### Quality impact

- **Interoperability:** every Provider Portal handles one code for a bad listing request, publish or withdraw.
- **Reliability:** `retryable` false stops resends that cannot succeed.
- **Trade-off:** the name says "listing" although a withdrawal carries no listing record. `error.message` names the field that is wrong.

### Approval

| Squad | Status |
|---|---|
| Squad 9 | Team 17 agreed on 31 December 2026. Team 18 has not been asked |
| Squad 10 | Team 20 proposed it. The squad has not confirmed it |
| Squad 4 | Not confirmed |

## 🔗 Liên kết kiến thức
- [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]]
- [[design-rationales/00-index|Design Rationales]]
- [[AGENTS|Project Rules]]
- [Team 17's PMS proposal, PM1 to PM13](https://github.com/8Knights-Squad-System-Architecture/pps-provider-portal-master/blob/main/design-rationales/integration-design-rationales/02-pms-shared-design-rationale.md)
- [Team 18 Decisions Log, K36, K37 and K57](https://github.com/8Knights-Squad-System-Architecture/cps-customer-portal-master/blob/main/design-rationales/01-decisions-log.md)
- [Squad 9 API contract 1.0.0, PMS responsibilities (PR #3)](https://github.com/8Knights-Squad-System-Architecture/squad-9-room-scanner-api-contract/blob/feature/contract-1.0.0/pp-provided/04-cross-ecosystem-pms.md)
