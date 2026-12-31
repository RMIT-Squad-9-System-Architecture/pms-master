---
tags: [api-contract, pms, kafka, provider-portal, milestone-1]
aliases: [PMS Contract Provider Portals, PMS provider portal operations, Listing Publication contract, Booking Relay provider leg]
status: proposed
created: 2026-12-01
---
# PMS contract, part 3: Provider Portal operations (draft 0.1)

> [!abstract] Summary
> The Provider Portal part of the PMS contract between Squad 9 and Squad 10: the Kafka messages between a Provider Portal and the PMS. A Provider Portal publishes and withdraws its shared rooms (module Listing Publication). Booking Relay forwards to the Provider Portal that owns the room the quotes, bookings and cancellations that part 2 receives from a Customer Portal, and the Provider Portal sends back the receptionist's decision. Rating Sharing answers each owning Provider Portal that asks for the rating summary that the customers of other squads gave its providers. The owning Provider Portal holds the rooms and records the booking as `OWNER_COLLECTED`: the owner of the room collects the money for its own room. Team 17 wrote this part. Every point is **Proposed by Squad 9** until Squad 10 confirms it. On 10 December 2026 Squad 9 proposed adding Squad 4 ([[design-rationales/01-pms-plan#13. Squad 4 joins with its Provider Portal|PMS plan section 13]]); Team 18 and Team 19 reviewed that on PR #12. Squad 4 confirmed it at design level on PR #16 on 17 December 2026; Team 20 has not confirmed it.

**Điều hướng:** ⬆ [[technical-documents/pms-contract/00-index|PMS Contract]] · [[technical-documents/pms-contract/01-search-operations|Part 1, search]] · [[technical-documents/pms-contract/02-booking-operations|Part 2, booking]] · [[technical-documents/pms-contract/04-payment-operations|Part 4, payment]] · [[design-rationales/01-pms-plan|PMS Plan]] · [[AGENTS|Project Rules]]

## 1. Scope and sources

| Item | Value |
|---|---|
| Part | Provider Portal operations: listings (module Listing Publication), the Provider Portal leg of a partner booking (module Booking Relay), partner rating summaries (module Rating Sharing) |
| Written by | Squad 9, Team 17 (Provider Portal). Team 17 builds Booking Relay; Squad 10's Provider Portal team builds Listing Publication; Squad 10's Customer Portal team builds Rating Sharing (PM3) |
| Participants | The Provider Portal of each participating squad: Squad 9, Squad 10 and, proposed, Squad 4 (in Squad 9, PMS Integration Service) and the PMS on Machine 5 |
| Level | Ultimo, Kafka only (BE-U09). There is no REST version |
| Status | Proposed by Squad 9 on 2026-12-01. It writes down, as contract text, the Provider Portal side that part 1 (section 10) and part 2 (sections 1, 7, 10 and open point 3 of section 12) already rely on. Team 19 reviewed it on 2026-12-01 (`ncpz` on PR #11); this revision answers that review in sections 3, 4.2, 8, 9, 11, 13 and 14. Team 18 reviewed it on 2026-12-01 (`trandat1305`), and Team 20 answered on the same day with its M1 position (`Quang6574`); the revision of 2026-12-01 records both in sections 3, 8, 9, 12, 13 and 14, with the same words as part 2 at 9f02592. On 11 December 2026 section 6.1 added one squad per ID and `LISTING_ID_CONFLICT`, after `Vinhle1710`'s review of PR #12; Team 20 has not confirmed it. On 31 December 2026 section 13 added PMS-API-11 to `INVALID_LISTING`, and the message key and the envelope fields `type`, `source` and `replyTo` for both listing operations: Team 20 proposed the code while it built LP-02 and Team 17 agreed; Squad 10 and Squad 4 have not confirmed it ([[design-rationales/01-pms-plan\|PMS Plan]], section 14) |
| Shared with parts 1 and 2 | The envelope (part 1, section 4.1), the shared types (part 1, section 5; part 2, section 5), the access rule (part 1, section 4.2) and, for bookings, the rules of part 2, sections 3, 4.3, 7 and 10 |

| Source | Text |
|---|---|
| BE-U09 | "Communicate with other ecosystems through the Property Management System using a message broker such as Kafka." |
| PP-PMS-S02 | A provider with an active PMS subscription shares its rooms with the other platforms |
| Lecturer, Project Discussion, 23 November 2026 | Each team of both squads contributes to the PMS and connects to it; the Provider Portal publishes its rooms to the PMS; "Each of you keep a copy of your PMS contract in your repository." |
| Lecturer, Project Discussion thread 5, 25 November 2026 | The 200 USD a year is "the fee an accommodation provider pays to have their rooms accessible to any platform participating in the PMS". When it ends, the rooms are no longer accessible on any platform |
| PMS plan, sections 3 to 10 | The PMS keeps static room data only (PM6); topics `pms.<domain>.<action>.request` and `.response` (PM4); Booking Relay waits 3 seconds for the owning Provider Portal and resends once after 1 second (PM5); `OWNER_COLLECTED` (PM13); subscription end (PM10, PM11) |
| Part 1, section 10 | The publish message carries the fields that Listing Search needs and that PM6 does not list: `maxGuests`, the branch, the provider's public data and `subscriptionValidTo` |
| Part 2, section 12, open point 3 | The Provider Portal part carries the same fields as part 2 to the owning Provider Portal, adds `deadlineAt`, `BOOKING_NOT_FOUND` keyed by `pmsBookingId`, the cancellation by key and the reconciliation of part 2, section 7, and names the reply that guarantees that no create can still commit |
| Team 18 K81 to K85, K90, K91 | The result `OUTCOME_UNKNOWN`, reconciliation by key, cancellation by key, finality of `BOOKING_NOT_FOUND`, and the owner deadline of `sentAt` plus 30 seconds with 5 seconds of tolerance |
| Team 17 D18-1 to D18-20 | Team 17's decisions on the PMS, in the D18 design of Squad 9's Provider Portal repository |
| Team 20, M1 position, 2026-12-01 | [`Quang6574` on PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11#issuecomment-7305397926): for M1 a `BOOKING_NOT_FOUND` of Squad 10's Provider Portal on a create miss is bare; it records a cancellation that arrives before the create, but `keyClosed` on that reply is unconfirmed; "first accepted" means durably recorded by the owning Provider Portal, not only forwarded by Booking Relay |
| Team 19, two guards, 2026-12-01 | `ncpz` on PR #11: the end of the subscription guards a first write and `deadlineAt` plus tolerance guards every attempt; neither ends, by itself, a forwarded create that is still unresolved; a refusal to a resend ends the create only when the owner durably recorded it for the same key |
| Messages 16, 20, 24, 28 and 29 in `technical-documents/external-systems/` (13 December 2026, Team 17 to Team 18; 13 December 2026, Team 18 to Team 17; 14 December 2026, Team 17 to Team 18; 14 December 2026, Team 18 to Team 17; 14 December 2026, Team 19 to Team 17) | The decision that every booking is `OWNER_COLLECTED` with the owner collecting and refunding, and the payment rules that follow from it. They replace Team 18 K63 as the basis of the refund. The rules are in part 4 |

## 2. Operations

| ID | Operation | Topics | From → to | PMS module | Requirements |
|---|---|---|---|---|---|
| PMS-API-10 | Publish or update a shared room | `pms.listing.publish.request` and `.response` | Provider Portal → PMS | Listing Publication | PP-PMS-S02, BE-U09 |
| PMS-API-11 | Withdraw a shared room | `pms.listing.withdraw.request` and `.response` | Provider Portal → PMS | Listing Publication | PP-PMS-S02 |
| PMS-API-12 | Quote for a customer of another squad | `pms.reservation.quote.request` and `.response` | PMS → owning Provider Portal | Booking Relay | BE-U09, INT-U01 |
| PMS-API-13 | Create a partner booking | `pms.reservation.create.request` and `.response` | PMS → owning Provider Portal | Booking Relay | PP-BOOK-S02, BE-U09, INT-U03 |
| PMS-API-14 | Cancel a partner booking | `pms.reservation.cancel.request` and `.response` | PMS → owning Provider Portal | Booking Relay | PP-BOOK-S02 |
| PMS-API-15 | Receptionist decision, one-way | `pms.reservation.outcome` | Owning Provider Portal → PMS | Booking Relay | PP-BOOK-S02, PP-MONEY-S01 |
| PMS-API-16 | Partner rating summaries, on request | `pms.rating.request` and `.response` | Provider Portal → PMS | Rating Sharing | PP-PMS-S02 |

The numbering continues from part 2 (PMS-API-09). Part 2's operations PMS-API-06 to PMS-API-09 map to this part as follows: a quote (PMS-API-06) is forwarded as PMS-API-12, a create (PMS-API-07) as PMS-API-13, a cancellation (PMS-API-08) as PMS-API-14, and Booking Relay turns PMS-API-15 into the outcome of PMS-API-09.

## 3. Rules for every Provider Portal operation

**Who talks to whom.** A Provider Portal connects only to its own squad's broker. The PMS is a client of the brokers of every participating squad (PM4), so a message never crosses from one squad's broker to the other's without passing through the PMS.

**Only public data reaches the PMS.** A Provider Portal publishes the public data that it already sends to its own Customer Portal in search answers (part 1, section 10). Never sent through the PMS: passwords, a provider's login email or phone, passports, birthdays, card data, PayPal accounts and Premium discounts (PM6, PM7).

**IDs.** `providerId`, `branchId`, `roomId`, `quoteId` and `bookingId` are the IDs of the owning Provider Portal, never IDs made by the PMS, so the same `roomId` leads from a search result (part 1) to the quote and the booking. `pmsListingId` and `pmsBookingId` are made by the PMS.

**Subscription (PM10, PM11).** A room is shared only while its provider's PMS subscription is active. The subscription ends at one UTC instant: 00:00 on the day after `subscriptionValidTo` in `branch.city.timeZone`, the same instant as `subscriptionExpiresAt` in part 2, section 3. Tokyo `2026-12-20` ends at `2026-12-20T15:00:00Z`; Seoul `2027-03-31` ends at `2027-03-31T15:00:00Z`; Ho Chi Minh City `2027-11-27` ends at `2027-11-27T17:00:00Z`. Booking Relay checks the end when it reads a new quote or create from a Customer Portal and refuses it from that instant, even when the customer paid earlier (part 2, section 3; Team 20 agrees). It does not check it again on cancellations, decisions or its own resends.

**Two separate guards (part 2, section 3).** The end of the subscription guards a **first write** of a key at the owning Provider Portal. The original `deadlineAt` plus 5 seconds guards **every attempt**. Neither ends, by itself, a create that Booking Relay has forwarded and that is still unresolved: Booking Relay keeps reconciling until the owner gives a definitive result.

**Stored result or first write.** A key is **accepted** when the owning Provider Portal has durably recorded it, not when Booking Relay has only forwarded it ([`Quang6574` on PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11#issuecomment-7305397926)). The owning Provider Portal tells two cases apart:
- **A key it has accepted.** It returns the stored result, booking or refusal, without checking the subscription or the room again. The binding of the request is still checked (part 4, section 4). A booking made before the end therefore continues (section 12).
- **A key it has not accepted.** This is a first write. It checks the live subscription and that the room is still shared **before it holds any room**, every time, also when the create is a resend in reconciliation and also when the customer paid before the end, and it never makes a first write after the end or after `deadlineAt` plus 5 seconds. After the end it refuses with `SUBSCRIPTION_INACTIVE`.

**A refusal to a resend (Team 18 and Team 19, PR #11).** When the refused create is a resend of a key that Booking Relay already forwarded, the refusal can race the commit of the earlier attempt, which may still be running at the owner. Such a refusal therefore ends the create only when the owning Provider Portal has durably recorded the refusal for the same `pmsBookingId`, so that no competing create can commit, and says so with `details.keyClosed` `true`, with the same meaning as in section 8. Without the flag the refusal is **bare**: Booking Relay keeps the create `OUTCOME_UNKNOWN`, keeps reconciling, and the requester refunds nothing. A create that Booking Relay can prove it never forwarded is not affected (part 2, section 7).
- **Squad 9's Provider Portal sends the flag.** It records every refusal of a create as the stored result of the key before it answers, and a resend that arrives while an earlier attempt of the key is still running finds that attempt's record and gets a retryable answer, never a refusal. So the race cannot happen there, and its refusals carry `keyClosed` `true`. The one exception is a create that fails the identity binding: it closes nothing and carries no `keyClosed` (part 4, section 4).
- **Squad 10's Provider Portal, M1.** It does not store a separate record for a refusal (Team 20 on PR #6), so for M1 its refusal of a resend is bare (section 14, point 2).

Example of the race (part 2, section 3, last row of the Tokyo table): the Sakura Hotel subscription ends at `2026-12-20T15:00:00Z`. Booking Relay forwards an attempt at 14:59:58, before the end, and gets no answer in time. Its resend after 15:00:00 reaches the owner while the first attempt may still be committing. If the owner refuses the resend with `SUBSCRIPTION_INACTIVE` and no `keyClosed`, Booking Relay cannot tell whether the first attempt booked the room, so it keeps reconciling. If no attempt booked the room, the payment is unused, and the owner refunds it under part 4, section 5.

**One business key per operation.** The responder handles each `correlationId` once and sends the stored response again for a resend (rule 8.3 of Squad 9's contract). A retryable error at the quote step is the exception: it is not stored, and each resend is checked again (part 2, section 4.3; part 4, section 3). A stored response of a create is sent again only after the binding check (part 4, section 4). The business keys are `roomId` with `listingVersion` for listings, `pmsBookingId` for bookings and `outcomeId` for decisions.

**Both directions.** Every rule applies to the Provider Portal of every participating squad. When a Squad 10 customer books a Squad 9 room, Squad 9's Provider Portal is the owning Provider Portal; when a Squad 9 customer books a Squad 10 room, Squad 10's Provider Portal is.

**A squad without a Customer Portal in the PMS.** Squad 4 takes part with its Provider Portal only ([[design-rationales/01-pms-plan#13. Squad 4 joins with its Provider Portal|PMS plan section 13]], proposed). Its Provider Portal is always the owning side: it never receives a booking made by its own squad's customers through the PMS. The PMS creates on its broker only the topics of this part (`pms.listing.*`, `pms.reservation.*`, `pms.rating.request` and `pms.rating.response`). It uses the envelope and the message types of this contract, whatever its own squad contract uses. It asks for the ratings of its providers through PMS-API-16 (section 11) and gets one summary for each partner squad whose customers reviewed a provider.

## 4. Messages and topics

### 4.1 Envelope

The envelope of part 1, section 4.1, with these values:

| Field | Rule in this part |
|---|---|
| `type` | `SharedListing`, `ListingWithdrawal`, `ListingAck`, `PartnerQuoteRequest`, `Quote`, `PartnerBookingRequest`, `PartnerCancellationRequest`, `PartnerBooking`, `PartnerBookingOutcome`, `PartnerPaymentOutcomeChanged`, `PartnerRatingRequest` or `PartnerRatingSummaries` |
| `source` | `PP` from a Provider Portal, `PMS` from the PMS |
| `squadCode` | On a listing request, on `pms.reservation.outcome` and on `pms.reservation.payment.outcome`: the squad of the Provider Portal. On a quote, create or cancel forwarded by Booking Relay: the squad whose customer asks, as in part 2. On `pms.rating.request` and `pms.rating.response`: the squad of the Provider Portal that asks (the squad whose customers wrote a review is `partnerSquadCode` in the payload, section 11). A response copies it from the request |
| `deadlineAt` | **Added for this part.** Timestamp in UTC, on `pms.reservation.create.request` only: the `sentAt` of the requester's attempt that Booking Relay forwards, plus 30 seconds (part 2, section 4.3, K91). Booking Relay keeps the same value on every resend of that create, also in reconciliation |

### 4.2 Topics

The consumer creates each topic on its broker (rule 8.4 of Squad 9's contract). Every topic has 3 partitions.

| Topic | Producer | Consumer | Created by | Key | Payload | Operation |
|---|---|---|---|---|---|---|
| `pms.listing.publish.request` | Provider Portal | PMS, Listing Publication | PMS | `roomId` | `SharedListing` | PMS-API-10 |
| `pms.listing.publish.response` | PMS, Listing Publication | The Provider Portal that sent it | That Provider Portal | `roomId` | `ListingAck` | PMS-API-10 |
| `pms.listing.withdraw.request` | Provider Portal | PMS, Listing Publication | PMS | `roomId` | `ListingWithdrawal` | PMS-API-11 |
| `pms.listing.withdraw.response` | PMS, Listing Publication | The Provider Portal that sent it | That Provider Portal | `roomId` | `ListingAck` | PMS-API-11 |
| `pms.reservation.quote.request` | PMS, Booking Relay | Owning Provider Portal | That Provider Portal | `roomId` | `PartnerQuoteRequest` | PMS-API-12 |
| `pms.reservation.quote.response` | Owning Provider Portal | PMS, Booking Relay | PMS | `roomId` | `Quote` | PMS-API-12 |
| `pms.reservation.create.request` | PMS, Booking Relay | Owning Provider Portal | That Provider Portal | `pmsBookingId` | `PartnerBookingRequest` | PMS-API-13 |
| `pms.reservation.create.response` | Owning Provider Portal | PMS, Booking Relay | PMS | `pmsBookingId` | `PartnerBooking` | PMS-API-13 |
| `pms.reservation.cancel.request` | PMS, Booking Relay | Owning Provider Portal | That Provider Portal | `pmsBookingId` | `PartnerCancellationRequest` | PMS-API-14 |
| `pms.reservation.cancel.response` | Owning Provider Portal | PMS, Booking Relay | PMS | `pmsBookingId` | `PartnerBooking` | PMS-API-14 |
| `pms.reservation.outcome` | Owning Provider Portal | PMS, Booking Relay | PMS | `pmsBookingId` | `PartnerBookingOutcome` | PMS-API-15 |
| `pms.reservation.payment.outcome` | Owning Provider Portal | PMS, Booking Relay | PMS | `orderId` | `PartnerPaymentOutcomeChanged` (part 4, section 6) | PMS-API-13, PMS-API-14 |
| `pms.rating.request` | Provider Portal | PMS, Rating Sharing | PMS | `correlationId` | `PartnerRatingRequest` | PMS-API-16 |
| `pms.rating.response` | PMS, Rating Sharing | The Provider Portal that sent it | That Provider Portal | `correlationId` | `PartnerRatingSummaries` | PMS-API-16 |

Create, cancel and outcome use `pmsBookingId` as key. Create and cancel are on different topics, so nothing guarantees which of them arrives first. Neither side relies on an order: the owning Provider Portal keeps one record per `pmsBookingId`, and that stored state makes either order safe (sections 8 and 9).

**Access.** The PMS user of part 1, section 4.2 may also write the request topics and read the response topics of PMS-API-12 to PMS-API-14, read `pms.rating.request` and write `pms.rating.response`, and create and read `pms.listing.*.request`, `pms.reservation.*.response`, `pms.reservation.outcome` and `pms.reservation.payment.outcome`. In Squad 9, PMS Integration Service (principal `pp-pms`) may write `pms.listing.*.request`, `pms.rating.request`, `pms.reservation.*.response`, `pms.reservation.outcome` and `pms.reservation.payment.outcome`, and create and read the other topics of this part. Squad 10 grants the same to its Provider Portal. Each Provider Portal writes `pms.reservation.payment.outcome` only for its own orders, and Booking Relay accepts a message of that topic only from the owner of the order (part 4, section 6).

### 4.3 Timing and resends

- **Listings (PMS-API-10, PMS-API-11).** The Provider Portal is the requester and follows rule 8.3 of Squad 9's contract: it waits 10 seconds, resends after 2, 4 and 8 seconds with the same `correlationId`, and gives up after the fourth attempt. It then retries later on its own schedule; Squad 9's PMS Integration Service marks the publication `FAILED` and its scheduler publishes again.
- **Quote, create, cancel (PMS-API-12 to PMS-API-14).** Booking Relay waits **3 seconds** for the owning Provider Portal and resends once after 1 second, so it can answer the Customer Portal within 7 seconds (PM5, part 2, section 4.3). The owning Provider Portal therefore aims to answer within 2 seconds.
- **Two time limits on a create** (part 2, section 4.3): Booking Relay forwards an attempt only within 10 seconds of its `sentAt`, and passes `deadlineAt` = `sentAt` + 30 seconds. The owning Provider Portal creates nothing after `deadlineAt`, with 5 seconds of tolerance for clock skew. Team 20 confirmed these values for Squad 10's Provider Portal on 2026-12-01 (part 2, section 4.3).
- **Result not known in 7 seconds.** For a quote, Booking Relay answers the Customer Portal as part 2, section 6 says. For a create or a cancel it reconciles (section 8, part 2, section 7): it resends to the owning Provider Portal with the same `pmsBookingId` and the original `deadlineAt` every minute for 30 minutes, then about every 10 minutes, until it gets a definitive answer.
- **Ratings (PMS-API-16).** The Provider Portal is the requester. It waits **5 seconds** for an answer and resends up to two times (three attempts) with the same `correlationId`, a new `messageId` and `attempt` increased by 1. Rating Sharing answers inside those 5 seconds. After the third attempt without an answer the Provider Portal shows "ratings not available", never zero, and asks again the next time the receptionist opens the page.
- **Decisions (PMS-API-15).** The owning Provider Portal publishes each decision through its outbox and keeps publishing it until the broker accepts it. Booking Relay handles each `outcomeId` once.
- **Clocks.** Every machine that sends or reads `pms.*` topics synchronises its clock over NTP.

## 5. Shared types

The types of part 1, section 5 (`Money`, `CityRef`, `BranchRef`) and of part 2, section 5 (`BookingStatus`, `CancelledBy`) are used unchanged. `RoomType`, `ProviderCategory` and `Amenity` are those of Squad 9's contract (`01-shared-types.md`). Every price is in `USD`.

Types added by this part:

| Type | Values | Rule |
|---|---|---|
| `ListingState` | `PUBLISHED`, `WITHDRAWN` | State of a shared room in the PMS copy |
| `WithdrawalReason` | `PROVIDER_UNSHARED`, `ROOM_ARCHIVED`, `SUBSCRIPTION_ENDED` | Why a room leaves the PMS |

## 6. PMS-API-10 and PMS-API-11 Listings

### 6.1 Publish or update (`SharedListing` → `ListingAck`)

A Provider Portal sends a room only while its provider's subscription is active and the room has at least one image. It sends the **whole** record again, with a higher `listingVersion`, whenever the room, its branch or its provider's public profile changes, and when the subscription is renewed (section 11). Listing Publication never merges single fields: it keeps the record with the highest `listingVersion` and ignores older ones.

**One squad per ID.** The first accepted publish of a `roomId` or a `provider.providerId` makes its `squadCode` the holder of that ID, also after a withdrawal. A withdrawal marker alone holds nothing (section 6.2). Listing Publication refuses a publish with `LISTING_ID_CONFLICT`, and keeps what it holds, when another squad holds the `roomId` or the `provider.providerId`. The same check applies to a withdrawal (section 6.2), and it runs before any `listingVersion` is compared. A requester can therefore find a room of any squad by its ID alone (part 1, section 3).

| Field | Type | Required | Rule |
|---|---|---|---|
| `roomId` | string (UUID) | yes | The room in the owning Provider Portal |
| `listingVersion` | integer | yes | Increases on every change |
| `provider` | object | yes | `providerId` (UUID), `name`, `category` (`ProviderCategory`), `logoUrl` (`https://` URL or null), `description` (public, at most 2,000 characters, empty string when none), `publicContact.website` (URL or null), `publicContact.phone` (E.164 or null). Public data only |
| `branch` | object | yes | `branchId`, `name`, `address`, `city` (`CityRef` with `cityCode`, `name`, `countryCode`, `timeZone`, PM12) |
| `name` | string | yes | Room name. UTF-8: names may be in Thai or another local script |
| `roomType` | `RoomType` | yes | |
| `description` | string | yes | At most 2,000 characters, empty string when none |
| `maxGuests` | integer | yes | Adults plus children that one room holds |
| `amenities` | array of `Amenity` | yes | |
| `imageUrls` | array of string | yes | 1 to 10 public `https://` URLs that do not expire; the first is the cover |
| `basePricePerNight` | `Money` | yes | Without any discount. Listing Search shows it as `pricePerNight` |
| `totalRooms` | integer | yes | Total rooms of this type, not availability for a stay (PM6). Listing Search shows it as `availableQuantity` |
| `subscriptionValidTo` | date | yes | Last day of the provider's paid subscription, including a next year already paid (section 11). Read in `branch.city.timeZone`; the subscription ends at 00:00 the next day. It stays inside the PMS (part 1, section 10) |

Response `ListingAck`

| Field | Type | Rule |
|---|---|---|
| `roomId` | string (UUID) | |
| `pmsListingId` | string | Given by the PMS, stable for the room, also after a withdrawal and a new publication |
| `listingVersion` | integer | The version the PMS now holds |
| `state` | `ListingState` | |

**Only the latest request counts.** The Provider Portal applies an answer only when it answers its latest request for that room (by `correlationId`). An answer to an older version, including `STALE_LISTING_VERSION`, is dropped.

Example: Squad 10's Provider Portal publishes the Standard Double Room of Sakura Hotel that part 2 books.

```json
{
  "messageId": "4b9e2c7a-8d1f-4e6b-a3c5-9f0d2e7b1a64",
  "correlationId": "1c6f8a3e-2b9d-4f7a-8e5c-3d0b9a6f2e17",
  "type": "SharedListing",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "replyTo": "pms.listing.publish.response",
  "attempt": 1,
  "sentAt": "2026-11-30T08:00:00Z",
  "payload": {
    "roomId": "c9e4b2a7-6f1d-4a3c-8e5b-2d7f0a9c6e31",
    "listingVersion": 3,
    "provider": {
      "providerId": "3d8f1a6c-9e2b-4c7d-8a5f-0b6e2d9c4a17",
      "name": "Sakura Hotel",
      "category": "HOTEL",
      "logoUrl": "https://pp.squad10.example/media/providers/3d8f1a6c/logo.webp",
      "description": "Business hotel five minutes from Shinjuku Station, with a 24-hour front desk.",
      "publicContact": { "website": "https://sakura-hotel.example", "phone": "+81333561234" }
    },
    "branch": {
      "branchId": "7a2c5e9f-1d4b-4e8a-b6c3-9f0d2a7e5b48",
      "name": "Sakura Hotel Shinjuku",
      "address": "3-12-1 Shinjuku, Shinjuku-ku",
      "city": { "cityCode": "JP-TYO", "name": "Tokyo", "countryCode": "JP", "timeZone": "Asia/Tokyo" }
    },
    "name": "Standard Double Room",
    "roomType": "DOUBLE_BED",
    "description": "Double room of 18 m2 on a high floor, with a work desk and blackout curtains.",
    "maxGuests": 2,
    "amenities": ["FREE_WIFI", "AIR_CONDITIONING", "PRIVATE_BATHROOM"],
    "imageUrls": ["https://pp.squad10.example/media/rooms/c9e4b2a7/1.webp", "https://pp.squad10.example/media/rooms/c9e4b2a7/2.webp"],
    "basePricePerNight": { "currency": "USD", "value": "120.00" },
    "totalRooms": 10,
    "subscriptionValidTo": "2027-11-27"
  }
}
```

```json
{
  "messageId": "9d3a6f1c-4e8b-4b2d-9a7e-5c1f0b8d2e43",
  "correlationId": "1c6f8a3e-2b9d-4f7a-8e5c-3d0b9a6f2e17",
  "type": "ListingAck",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-11-30T08:00:01Z",
  "status": "OK",
  "payload": {
    "roomId": "c9e4b2a7-6f1d-4a3c-8e5b-2d7f0a9c6e31",
    "pmsListingId": "e2b7c4a9-1d6f-4e3b-8a5c-7f0d9b2e6a18",
    "listingVersion": 3,
    "state": "PUBLISHED"
  }
}
```

**Countries of a squad.** A Provider Portal publishes only listings in its own squad's countries, by `branch.city.countryCode`: Squad 9 in Vietnam and Thailand (`VN`, `TH`), Squad 10 in South Korea and Japan (`KR`, `JP`), Squad 4 in France and Germany (`FR`, `DE`). The publishing portal enforces this rule. Listing Publication does not check it for now, and a check there can follow if Team 20 agrees (`ncpz` on PR #12). Example: Squad 4 publishes two rooms in Paris with different IDs, and it does not publish a room in Tokyo.

### 6.2 Withdraw (`ListingWithdrawal` → `ListingAck`)

| Field | Type | Required | Rule |
|---|---|---|---|
| `roomId` | string (UUID) | yes | |
| `listingVersion` | integer | yes | Higher than the `listingVersion` that Listing Publication holds for this room and this squad, from a publish or a withdrawal |
| `reason` | `WithdrawalReason` | yes | A disabled or deleted provider is sent as `PROVIDER_UNSHARED` for each of its rooms; an archived branch as `ROOM_ARCHIVED` for each of its rooms |

The answer is a `ListingAck` with `state` `WITHDRAWN`. A withdrawal stops new quotes and bookings at once (part 1, section 3); bookings already made continue (PM11).

**Owner first.** Listing Publication compares the `squadCode` of the envelope with the squad that holds the `roomId` before it looks at `listingVersion`. A withdrawal of a room that another squad holds is refused with `LISTING_ID_CONFLICT`. The listing and its version stay as they are, and the room stays quotable (section 6.1).

**A room that Listing Publication does not know yet.** A publish and a withdrawal travel on two topics (section 4.2), so nothing guarantees which of them arrives first. A withdrawal can arrive before the publish that it follows. Listing Publication then does not answer `ROOM_NOT_FOUND`. It stores a **withdrawal marker** for the `squadCode` of the envelope and the `roomId`, at the `listingVersion` of the withdrawal, gives the room a `pmsListingId`, and answers `OK` with `state` `WITHDRAWN`.

- The marker belongs to that `squadCode` only. It does not hold the `roomId`: it neither refuses nor hides a publish of the same `roomId` by another squad. Several squads can therefore have a marker for one `roomId`.
- A publish of the same squad with a `listingVersion` that is not higher than its marker is refused with `STALE_LISTING_VERSION`, and the room stays hidden.
- A publish of the same squad with a higher `listingVersion` is accepted. It keeps the `pmsListingId` of its marker, and `state` becomes `PUBLISHED`.
- The first accepted publish of the `roomId`, by any squad, makes that squad its holder (section 6.1). Listing Publication then drops the markers that other squads have for it.
- A withdrawal with a `listingVersion` that is not higher than the listing, or than the marker of the same squad, is refused with `STALE_LISTING_VERSION`. A resend of the same withdrawal, with the same `correlationId`, gets the same answer (section 4.3).
- Listing Publication keeps the marker as long as it keeps its records of listings. The marker does not expire when stored results of resends do.

Example 1: a withdrawal that arrives before the publish. Squad 10's Provider Portal archives room R and sends the withdrawal at `listingVersion` 2. Its publish at version 1 is still on its way.

```json
{
  "messageId": "6a1d8f3b-2c9e-4b7a-9d5f-1e8c0a3b7d92",
  "correlationId": "d3f7a1c9-5b2e-4a8d-9c6f-0e4b8a2d7f15",
  "type": "ListingWithdrawal",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "replyTo": "pms.listing.withdraw.response",
  "attempt": 1,
  "sentAt": "2026-12-15T09:00:00Z",
  "payload": {
    "roomId": "5b8d2e7a-3c1f-4d9b-8a6e-7f0c4b2d9e51",
    "listingVersion": 2,
    "reason": "ROOM_ARCHIVED"
  }
}
```

```json
{
  "messageId": "b7e2c9a4-1f6d-4e3b-8a5c-9d0f2b6e4a73",
  "correlationId": "d3f7a1c9-5b2e-4a8d-9c6f-0e4b8a2d7f15",
  "type": "ListingAck",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-12-15T09:00:01Z",
  "status": "OK",
  "payload": {
    "roomId": "5b8d2e7a-3c1f-4d9b-8a6e-7f0c4b2d9e51",
    "pmsListingId": "a4c8e1b7-6d2f-4b9a-8e3c-0f7d5a2b9c64",
    "listingVersion": 2,
    "state": "WITHDRAWN"
  }
}
```

The publish at version 1 then arrives. Version 1 is not higher than the marker at 2, so Listing Publication answers `STALE_LISTING_VERSION` and the room stays hidden. If the Provider Portal later publishes R at version 3, Listing Publication accepts it, answers `OK` with `state` `PUBLISHED`, and the `pmsListingId` is still the one of the marker.

Example 2: a withdrawal from a squad that does not hold the room. Squad 9's Provider Portal publishes room R at `listingVersion` 3. Squad 10's Provider Portal publishes the same `roomId`, and Listing Publication refuses it with `LISTING_ID_CONFLICT`. Squad 10's Provider Portal then withdraws R at `listingVersion` 4. Listing Publication answers `LISTING_ID_CONFLICT` again, and R stays published and quotable at version 3. A withdrawal of R at version 4 from Squad 9's Provider Portal is accepted, and R becomes `WITHDRAWN`.

Example 3: a marker of a squad that does not own the room. Room S is a room of Squad 9 that Listing Publication does not know yet. By a fault, Squad 10's Provider Portal sends a withdrawal of S at `listingVersion` 5. Listing Publication stores a marker for (`SQUAD-10`, S) and answers `OK`. Squad 9's Provider Portal then publishes S at `listingVersion` 1. The marker of Squad 10 does not count for Squad 9, so the publish is accepted and Squad 9 holds S. A later withdrawal of S from Squad 10 gets `LISTING_ID_CONFLICT`. In example 1 the late publish is refused because the newer marker is the owner's own.

## 7. PMS-API-12 Quote

Booking Relay forwards a quote request of part 2 (PMS-API-06) to the owning Provider Portal.

| Field | Type | Required | Rule |
|---|---|---|---|
| `pmsListingId` | string | yes | |
| `roomId` | string (UUID) | yes | |
| `checkIn`, `checkOut` | date | yes | Rules of PP-API-06: at most 30 nights, `checkIn` not before today in the branch's time zone |
| `quantity` | integer | yes | 1 to 20 |

The answer `Quote` is that of PP-API-06 with these values: `pricePerNight` is the base price, `discount` is always null because the PMS never carries Premium (PM6), `total` equals `subtotal`, and `expiresAt` is 15 minutes after the quote. Booking Relay adds the owning `squadCode` when it answers the Customer Portal.

The quote holds no room (Team 18 K67). The quote also carries the payment link, the payment session, the cancellation policy and the return addresses, and the request carries `orderId`, `replacesOrderId`, `guests`, `successUrl` and `cancelUrl` (part 4, section 3). **The owning Provider Portal stores the quote**, and the create of section 8 uses its stored price and dates (D18-8).

## 8. PMS-API-13 Create a partner booking

Booking Relay forwards a create of part 2 (PMS-API-07) with the fields of that create and the PMS booking reference.

| Field | Type | Required | Rule |
|---|---|---|---|
| `pmsBookingId` | string, at most 64 characters | yes | Made by Booking Relay (part 2, section 3). The owning Provider Portal creates at most one booking for each value |
| `quoteId` | string (UUID) | yes | From PMS-API-12 |
| `roomId` | string (UUID) | yes | As in the quote |
| `checkIn`, `checkOut` | date | yes | As in the quote |
| `quantity` | integer | yes | As in the quote |
| `requestingSquadCode` | string | yes | The squad whose customer books; equal to the envelope's `squadCode` |
| `orderId` | string (UUID) | yes | The requester's order, as in the create of part 2; unique only within `requestingSquadCode`. The owner finds the order of the quote and the payment by the pair, and refuses a create that does not match it (part 4, section 4) |
| `guest` | object | yes | `fullName`, `email`, `phone`, `countryCode` only (PM7). It is the `customer` object of part 2, under the name this leg uses |
| `adults`, `children` | integer | yes | `adults` at least 1; `quantity` at most `adults` + `children` |
| `payment` | object | yes | `mode` `OWNER_COLLECTED` and `paymentSessionId` (the value of the quote, which the owner verifies itself; part 4, section 4). The fields `status`, `collectedBySquadCode`, `amount` and `capturedAt` of the earlier flow are removed |

Response `PartnerBooking`

| Field | Type | Rule |
|---|---|---|
| `pmsBookingId` | string | |
| `bookingId` | string (UUID) | The booking in the owning Provider Portal |
| `status` | `BookingStatus` | `PENDING_APPROVAL` after a create; the booking does not expire (PP-BOOK-S02) |
| `roomId` | string (UUID) | |
| `checkIn`, `checkOut` | date | |
| `quantity`, `adults`, `children` | integer | |
| `total` | `Money` | The quote `total` |
| `cancelledBy` | `CancelledBy` or null | |
| `cancellationReason` | string or null | At most 500 characters |
| `createdAt`, `updatedAt` | timestamp | |

Booking Relay adds the Customer Portal's `orderId`, the owning `squadCode`, `provider`, `branch` and `roomName` from its copy when it answers the Customer Portal (part 2, section 7).

**`OWNER_COLLECTED` (PM13).** The owner of the room collects the payment for its own room. This replaces Team 17 D18-4 and D18-12. The owning Provider Portal holds the rooms and records the booking, and keeps `total` so the receptionist sees the price. The payment flow is defined in [[technical-documents/pms-contract/04-payment-operations|part 4]]: the owner verifies the payment, refunds an unused payment, and decides a cancellation. The fields `collectedBySquadCode` and `capturedAt` of the booking, and the rules of this part that had the requesting squad refund its capture, were the earlier flow and are removed.

**Rules of the owning Provider Portal (Team 18 K81 to K85, K91).**
- It looks up `pmsBookingId` first. A resend with a known key never creates a second booking: it returns the stored result, after the owner has checked that the request binds to that key (part 4, section 4).
- It creates nothing after `deadlineAt` plus 5 seconds. For a key it holds nothing for, it answers `BOOKING_NOT_FOUND` (`retryable` false).
- It accepts the create only if the room is still shared and the subscription active, checked live for every key it has not seen (section 3), the quote is valid (below), and enough rooms are free when the booking arrives.
- A quote that expired is still accepted when the verified payment came at or before the quote's `expiresAt`, because the customer paid in time. A payment after it is refused with `QUOTE_EXPIRED` and refunded in full (part 4, section 4).

**Which `BOOKING_NOT_FOUND` is final (part 2, section 7, open point 3).** A `BOOKING_NOT_FOUND` on this leg ends the create only when the owning Provider Portal guarantees that no delayed or already-running create can still commit for that `pmsBookingId`. **This part names the reply that carries the guarantee:** the error's `details.keyClosed` is `true`.
- An owning Provider Portal sets `keyClosed` to `true` only after it has committed a closed record for the key, so that a later or still-running create with that key finds the record and books nothing. Squad 9's Provider Portal does this for every `BOOKING_NOT_FOUND` on this leg (Team 17 D18-14). The one exception is a create whose payment is pending or unknown at the owner, or is paid and not yet refunded: the reply is then bare, also from Squad 9's Provider Portal (part 4, section 4).
- A `BOOKING_NOT_FOUND` without `keyClosed`, or with `false`, is **bare**: Booking Relay keeps the create `OUTCOME_UNKNOWN` and keeps resending it with the original `deadlineAt` (part 2, section 7; Team 18 K90; Team 17 D18-18). Squad 10's Provider Portal stores no closed record for M1, so its `BOOKING_NOT_FOUND` on a create miss is bare until Team 20 stores closed keys durably (Team 20's M1 position, [`Quang6574` on PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11#issuecomment-7305397926); open point 2).
- Booking Relay never passes this leg's `BOOKING_NOT_FOUND` on to the Customer Portal. It sends `CREATE_RESOLVED` with `FAILED` and `failureCode` `NOT_CREATED` only after a `BOOKING_NOT_FOUND` with `keyClosed` `true`.

Example: the create of part 2, forwarded by Booking Relay to Squad 10's Provider Portal. The requester's attempt 1 was sent at 09:05:00, so `deadlineAt` is 09:05:30.

```json
{
  "messageId": "5e8c1a4f-7b2d-4c9e-a6f3-0d9b2e7c4a85",
  "correlationId": "2f6c8a1e-5d3b-4a9f-8e7c-1b4d6f0a9c35",
  "type": "PartnerBookingRequest",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-9",
  "replyTo": "pms.reservation.create.response",
  "attempt": 1,
  "sentAt": "2026-11-30T09:05:00Z",
  "deadlineAt": "2026-11-30T09:05:30Z",
  "payload": {
    "pmsBookingId": "6f8b2d4a-9c1e-4b7f-a3d5-0e2c8a6f1b94",
    "quoteId": "9b4e7c2a-1f6d-4a8b-b3e5-7c0d2f9a6e14",
    "roomId": "c9e4b2a7-6f1d-4a3c-8e5b-2d7f0a9c6e31",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-27",
    "quantity": 1,
    "requestingSquadCode": "SQUAD-9",
    "orderId": "5d2a8f1c-7b3e-4c9d-a6f2-8e1b4c7d0a93",
    "guest": { "fullName": "Linh Nguyen", "email": "linh.nguyen@mail.example", "phone": "+84901234567", "countryCode": "VN" },
    "adults": 2,
    "children": 0,
    "payment": {
      "mode": "OWNER_COLLECTED",
      "paymentSessionId": "b8e2c4a6-3d1f-4e7b-9a5c-0f2d6b8e4a13"
    }
  }
}
```

```json
{
  "messageId": "8a2f6d9c-3e1b-4a7f-b5c8-6d0e2a9f4b17",
  "correlationId": "2f6c8a1e-5d3b-4a9f-8e7c-1b4d6f0a9c35",
  "type": "PartnerBooking",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-11-30T09:05:01Z",
  "status": "OK",
  "payload": {
    "pmsBookingId": "6f8b2d4a-9c1e-4b7f-a3d5-0e2c8a6f1b94",
    "bookingId": "e1c7a4d9-3b6f-4e2a-8d5c-9f0b2a6e7c31",
    "status": "PENDING_APPROVAL",
    "roomId": "c9e4b2a7-6f1d-4a3c-8e5b-2d7f0a9c6e31",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-27",
    "quantity": 1,
    "adults": 2,
    "children": 0,
    "total": { "currency": "USD", "value": "360.00" },
    "cancelledBy": null,
    "cancellationReason": null,
    "createdAt": "2026-11-30T09:05:01Z",
    "updatedAt": "2026-11-30T09:05:01Z"
  }
}
```

Example of a final `BOOKING_NOT_FOUND` from Squad 9's Provider Portal, in reconciliation, for a create it never made:

```json
{
  "messageId": "3c7e1b5a-9f2d-4e8c-a4b6-1d0f7c3e9a52",
  "correlationId": "b6d2f8a4-1c9e-4b3f-8a7d-5e0c2b9f6a31",
  "type": "PartnerBooking",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-11-30T10:16:00Z",
  "status": "ERROR",
  "error": {
    "code": "BOOKING_NOT_FOUND",
    "message": "No booking was made for this PMS booking reference, and none can be made.",
    "retryable": false,
    "details": { "pmsBookingId": "0a9c3e7b-5d2f-4b8a-9e6c-2f1d8b4a7c63", "keyClosed": true }
  },
  "payload": null
}
```

## 9. PMS-API-14 Cancel a partner booking

| Field | Type | Required | Rule |
|---|---|---|---|
| `pmsBookingId` | string | yes | Allocated by Booking Relay when the quote succeeded (part 2, section 3), so it exists before any create. The owner may meet it first in a cancellation |
| `requestingSquadCode` | string | yes | **Added.** The squad of the requester, as authenticated by Booking Relay. With `orderId` it names the order of the quote and the payment |
| `orderId` | string (UUID) | yes | **Added.** The order of the requester, unique only within `requestingSquadCode` |
| `cancelledBy` | `CancelledBy` | yes | `CUSTOMER` for a request from another squad's customer |
| `reason` | string or null | no | At most 500 characters |
| `requestedAt` | timestamp (UTC) | yes | When the requester's backend received the customer's request. Passed on unchanged in every resend. The owner judges the policy by it, not by `sentAt` (part 4, section 7) |
| `createUnresolved` | boolean | no | Present only when `true`: the create of this order has no final result. The owner accepts the cancellation, records it before anything else, bars any later create with this `pmsBookingId`, and refunds in full without judging the policy. Booking Relay does not send it to `SQUAD-4` (part 4, section 7) |

The answer is the `PartnerBooking` of section 8 with `status` `CANCELLED` and `cancelledBy`. This normal answer, for a cancellation that finds a booking, needs no flag: `keyClosed` matters only on a `BOOKING_NOT_FOUND`. The owner decides the cancellation by the `cancellationPolicy` of its quote and by `requestedAt`, and refunds (part 4, section 7; PM13). A booking stays cancellable after the subscription ends (PM11).

**Bind the cancellation to its order.** The owner resolves the cancellation by `(requestingSquadCode, orderId)` among the quotes it issued, and checks `pmsBookingId` against the one it holds for that order, if it holds one. The closed key, the cancellation record and any refund belong to that order. If the owner holds no quote for the pair, or `pmsBookingId` belongs to another order or requester, it answers `INVALID_REQUEST` and changes nothing: no booking, no closure and no refund on any other order. A payment that is captured late on the session of the cancelled order is an unused payment of that same verified order, and the owner reconciles it against that order and refunds it under part 4, section 5. The booking stays closed while the payment is reconciled on its own (part 4, R1 and R8): the owner keeps looking for the payment of a closed order until it is refunded.

**The refund in the answer.** The answer carries `refund` (part 4, section 6): the amount, the status, the `version` of the owner and the `failureReason` of a failed refund. It is null when there is no refund. Example, a fragment of the payload of a cancellation that refunds in full (the other fields are those of `PartnerBooking`):

```json
"refund": {
  "amount": { "currency": "USD", "value": "360.00" },
  "status": "REFUND_PENDING",
  "version": 1
}
```

`failureReason` is present only when `status` is `REFUND_FAILED` (part 4, section 6).

**A refusal by the policy.** `CANCELLATION_NOT_ALLOWED` is final. Its `error.details` carries `pmsBookingId` and `refund` null, and may carry `denyReason`: `PAST_CHECKIN` or `INVALID_STATUS` (part 4, section 7). A requester that does not find `denyReason` shows its general text.

**Cancel by key (K84).** Booking Relay may send a cancellation at any time, also while the result of the create is unknown, and before or after the create arrives (section 4.2).

**Cancel before the create: the same flag as a create miss.** When the owning Provider Portal holds no booking for the key, it records that the key is cancelled, commits that record, and only then answers `BOOKING_NOT_FOUND` with `details.keyClosed` `true`. The flag means the cancellation is durably recorded for this `pmsBookingId` and no later or still-running create with that key can book. Only this reply lets Booking Relay report `CANCELLED` with `bookingId` null (Team 17 D18-5 and D18-20, part 2, section 8). Squad 9's Provider Portal always records the key first, so it always sends the flag.

A bare `BOOKING_NOT_FOUND` (no flag, or `false`), no answer, or `BOOKING_IN_PROGRESS` keeps the cancellation pending: Booking Relay keeps sending it in reconciliation with the same `pmsBookingId`, the requester shows the cancellation as pending and starts no refund.

Example: a Squad 10 customer books a Squad 9 room and cancels while the result is unknown, before the create has reached Squad 9's Provider Portal. Squad 9's Provider Portal records the key as cancelled and answers:

```json
{
  "messageId": "2d7a9f4c-6e1b-4c8a-b3d5-8f0e2c6a9b14",
  "correlationId": "4f1c8e6a-3b9d-4a2f-8c7e-6d0b3a9f2e51",
  "type": "PartnerBooking",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-11-30T10:20:01Z",
  "status": "ERROR",
  "error": {
    "code": "BOOKING_NOT_FOUND",
    "message": "No booking exists for this PMS booking reference. The cancellation is recorded and no booking can be made for it.",
    "retryable": false,
    "details": { "pmsBookingId": "0a9c3e7b-5d2f-4b8a-9e6c-2f1d8b4a7c63", "keyClosed": true, "refund": null }
  },
  "payload": null
}
```

Booking Relay reports `CANCELLED` with `bookingId` null. The owner refunds any payment of that order under part 4, section 5, and the requesting squad refunds nothing: it shows the refund state from `funds`.

**How the create ends after such a cancellation (part 2, section 7).** When the create of that key is still unresolved, Booking Relay now knows it can never commit, and ends it with one `CREATE_RESOLVED` with `FAILED` and `failureCode` `CANCELLED`, not `NOT_CREATED`. When the create was already resolved as `CREATED`, that result stays, and the cancellation is handled as a normal cancellation of that booking. The owner refunds at most once per order (part 4, section 5, rule R4), whatever the order in which the cancellation answer and the outcomes arrive.

Example of a bare answer, and how Squad 10's reply is treated for M1. Team 20 records a cancellation that arrives before any create, but `keyClosed` on that reply is unconfirmed for M1 ([`Quang6574` on PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11#issuecomment-7305397926)), so the reply is bare: the cancellation stays pending, Booking Relay keeps resending it, and the requester refunds nothing:

```json
{
  "messageId": "7c3e5a1f-9b2d-4e6c-a8f4-1d0b6e3c9a27",
  "correlationId": "8b2e6d4a-1f7c-4e9b-a5d3-0c8f2b6e1a94",
  "type": "PartnerBooking",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-11-30T10:20:01Z",
  "status": "ERROR",
  "error": {
    "code": "BOOKING_NOT_FOUND",
    "message": "No booking exists for this PMS booking reference.",
    "retryable": false,
    "details": { "pmsBookingId": "3e7b1d9a-8c4f-4a2e-b6d1-9f5c0a8e2b74" }
  },
  "payload": null
}
```

**Cancel while the create is still running (D18-1).** The owning Provider Portal answers `BOOKING_IN_PROGRESS` (`retryable` true) and changes nothing. Booking Relay sends the cancellation again, after 1 second and then in reconciliation, until the create has finished.

**A stay that has ended (D18-9).** For a booking that is `PENDING_APPROVAL` or `CONFIRMED`, while today, in the branch's time zone, is not after `checkOut`, the `cancellationPolicy` of the quote and `requestedAt` decide: the owning Provider Portal cancels the booking, or answers `CANCELLATION_NOT_ALLOWED` (above; example in part 2, section 8). The exception is `createUnresolved` `true`, which it accepts without judging the policy. After `checkOut` it answers `BOOKING_ENDED` and changes nothing. Squad 4's Provider Portal is the exception for `PENDING_APPROVAL`: it cancels such a booking at any time, also after `checkOut`, with a full refund (section 16.2). A cancellation of a booking that is already `CANCELLED` returns the stored result.

## 10. PMS-API-15 Receptionist decision (one-way)

The owning squad's receptionist approves or cancels a partner booking. The owning Provider Portal publishes the decision on `pms.reservation.outcome`; Booking Relay forwards it to the requesting Customer Portal as `BOOKING_CONFIRMED` or `BOOKING_CANCELLED` (part 2, PMS-API-09).

| Field | Type | Rule |
|---|---|---|
| `outcomeId` | string (UUID) | Booking Relay handles each value once |
| `pmsBookingId` | string | |
| `bookingId` | string (UUID) | |
| `status` | `CONFIRMED` or `CANCELLED` | |
| `cancelledBy` | `CancelledBy` or null | `RECEPTIONIST` when the receptionist cancels |
| `reason` | string or null | At most 500 characters, shown to the customer |
| `occurredAt` | timestamp | When the owning Provider Portal recorded the decision |
| `refund` | object or null | **Added.** With `CANCELLED`: the `refund` object of part 4, section 6 (`amount`, `status`, `version`, and `failureReason` of a failed refund). Null when nothing is refunded, and with `CONFIRMED` |

```json
{
  "messageId": "6b1d9f3a-2e7c-4a5b-8d4f-9c0a3e6b1d27",
  "correlationId": "6b1d9f3a-2e7c-4a5b-8d4f-9c0a3e6b1d27",
  "type": "PartnerBookingOutcome",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-11-30T11:20:00Z",
  "status": "OK",
  "payload": {
    "outcomeId": "f4a8c2e6-7d1b-4f9a-b3c5-0e6d2a8f4c19",
    "pmsBookingId": "6f8b2d4a-9c1e-4b7f-a3d5-0e2c8a6f1b94",
    "bookingId": "e1c7a4d9-3b6f-4e2a-8d5c-9f0b2a6e7c31",
    "status": "CONFIRMED",
    "cancelledBy": null,
    "reason": null,
    "refund": null,
    "occurredAt": "2026-11-30T11:19:58Z"
  }
}
```

Booking Relay turns `refund` into `funds` and `version` of the `BOOKING_CANCELLED` that it sends (part 2, section 9): `OWNER_REFUND` with the amount and `PENDING` while the refund runs, or `NONE` when `refund` is null. Example, the fields of the payload that differ when the receptionist cancels and the booking is refunded in full:

```json
{
  "status": "CANCELLED",
  "cancelledBy": "RECEPTIONIST",
  "reason": "The room is closed for repairs",
  "refund": { "amount": { "currency": "USD", "value": "360.00" }, "status": "REFUND_PENDING", "version": 1 }
}
```

## 11. PMS-API-16 Partner rating summaries (request and response)

The owning Provider Portal asks the PMS for the ratings that customers of the Customer Portals gave one of its providers, and shows them to the receptionist while the subscription is active (PP-PMS-S02). **It asks when it shows them and keeps no copy.** This replaces the one-way `pms.rating.snapshot` of the earlier draft: the PMS no longer pushes a summary to the Provider Portal, and the Provider Portal drops its stored summary.

A review is about a provider as a whole; Room is one rating category. The summary is therefore **one per provider and partner squad** (Team 17 D18-2). The Provider Portal never talks to a Customer Portal. Rating Sharing answers from the summaries that it holds, and each Customer Portal calculates the summary of its own customers' reviews (the Ratings part, agreed by Team 18 and Team 19 on 15 December 2026).

**Request `PartnerRatingRequest` on `pms.rating.request`** (key `correlationId`, `replyTo` `pms.rating.response`):

| Field | Type | Required | Rule |
|---|---|---|---|
| `providerIds` | array of string (UUID) | yes | 1 to 100 providers of the requesting squad, each with at least one shared room |

**Answer `PartnerRatingSummaries` on `pms.rating.response`** (key `correlationId`, same `correlationId` as the request):

| Field | Type | Rule |
|---|---|---|
| `summaries` | array | One row for each provider and partner squad whose summary Rating Sharing holds. Empty when it holds none |
| `summaries[].providerId` | string (UUID) | A provider of the request |
| `summaries[].partnerSquadCode` | string | The squad whose customers wrote the reviews. It can be the squad of the asking Provider Portal as well as the other squads |
| `summaries[].overallAverage` | number or null | One decimal. Null when the source answered that it has no review yet |
| `summaries[].reviewCount` | integer | 0 or more |
| `summaries[].asOf` | timestamp | When the Customer Portal calculated the values. It stays the same when Rating Sharing passes on an older summary |
| `missingSources` | array | `providerId` and `partnerSquadCode` of each source that did not answer and has no valid summary. Empty when none is missing |

Example, a Provider Portal of Squad 10 asks for two providers. `SQUAD-9` did not answer for the second one:

```json
{
  "messageId": "7c1e5a90-2b34-4d6f-8a1c-5e9d3f7b2a10",
  "correlationId": "e4a87f31-6d29-4b05-9c3e-1a7b5d9f2c68",
  "type": "PartnerRatingRequest",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-12-15T09:30:00Z",
  "replyTo": "pms.rating.response",
  "attempt": 1,
  "payload": {
    "providerIds": [
      "0e8c4a62-7b1d-4f93-a5c6-3d2e9b8f1a47",
      "9a3f6d18-c4e2-4b70-8d15-6f1b7e0c3a92"
    ]
  }
}
```

```json
{
  "messageId": "7c1e5a90-2b34-4d6f-8a1c-5e9d3f7b2a11",
  "correlationId": "e4a87f31-6d29-4b05-9c3e-1a7b5d9f2c68",
  "type": "PartnerRatingSummaries",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-10",
  "sentAt": "2026-12-15T09:30:01Z",
  "status": "OK",
  "payload": {
    "summaries": [
      { "providerId": "0e8c4a62-7b1d-4f93-a5c6-3d2e9b8f1a47", "partnerSquadCode": "SQUAD-9", "overallAverage": 4.0, "reviewCount": 10, "asOf": "2026-12-15T09:24:00Z" },
      { "providerId": "0e8c4a62-7b1d-4f93-a5c6-3d2e9b8f1a47", "partnerSquadCode": "SQUAD-10", "overallAverage": 4.6, "reviewCount": 30, "asOf": "2026-12-15T09:29:00Z" },
      { "providerId": "9a3f6d18-c4e2-4b70-8d15-6f1b7e0c3a92", "partnerSquadCode": "SQUAD-10", "overallAverage": null, "reviewCount": 0, "asOf": "2026-12-15T09:29:00Z" }
    ],
    "missingSources": [
      { "providerId": "9a3f6d18-c4e2-4b70-8d15-6f1b7e0c3a92", "partnerSquadCode": "SQUAD-9" }
    ]
  }
}
```

**What the Provider Portal shows**
- A row with `overallAverage` null and `reviewCount` 0 means that the source answered and counts no review. The Provider Portal shows "No reviews yet" for that source, never zero stars.
- A `missingSources` entry means that a source is not available. The Provider Portal shows the rows that it has and says that some sources are missing. **An unavailable source is never zero reviews.**
- The Provider Portal consumes the summary only, never the reviews behind it. It shows each partner squad's row, and may add up the rows weighted by `reviewCount`.

**What Rating Sharing does for the Provider Portal**
- It answers with the rows that it has and lists the sources that it lacks, instead of waiting for them past the 5 seconds of section 4.3. How it gets and refreshes the summaries from the Customer Portals, and how long it keeps an older one, is in [[technical-documents/pms-contract/05-rating-operations#3.2 The copy in Rating Sharing|part 5, section 3.2]] and [[technical-documents/pms-contract/05-rating-operations#3.3 Missing source and zero reviews|section 3.3]]. The Provider Portal only sees `asOf` and `missingSources`.
- It answers `INVALID_REQUEST` (`retryable` false, `details.providerIds` with the ids concerned) when a `providerId` is not a provider of the requesting squad with a shared room, or when `providerIds` is empty or has more than 100 entries.

The display rule for missing sources follows the [[design-rationales/01-pms-plan#PM15. Ratings of a squad without a Customer Portal|PM15 rationale]] and [Team 18's review of PR #16](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/16#issuecomment-7832840261).

## 12. Subscription and renewal

- Each Provider Portal collects the 200 USD yearly subscription of its own providers (PM9, PP-PMS-S01).
- **Checks (PM10).** Listing Search leaves out rooms whose subscription has ended (part 1, section 3). Booking Relay checks `subscriptionValidTo` when it reads a new quote or create (part 2, section 3). A PMS job withdraws those rooms every minute; both checks apply before it runs. The owning Provider Portal also checks its own subscription for a new quote or create.
- **End (PM11).** Booking Relay refuses new quotes and creates from the end instant of section 3, even when the customer paid earlier; Team 20 agrees (part 2, section 12, point 7). Bookings already pending or confirmed continue to their end. The lecturer confirmed that the rooms are then not accessible on any platform; letting earlier bookings finish is Squad 9's reading, which Team 20 supports subject to the lecturer's confirmation. Part 2, section 12, point 9 keeps it apart from the customer cancellation cutoff.
- **Renewal (Team 17 D18-3).** A provider may pay for the next year during the last 30 days of the current one. The next year starts the day after the current one ends. Once it is paid, the Provider Portal publishes every shared room again with the new `subscriptionValidTo`, so the rooms are never withdrawn and `pmsListingId` stays the same. A provider who renews after the end buys a new subscription; its rooms were withdrawn and are published again after payment.

## 13. Errors

Every error is a response with `status` `ERROR`, the `error` object of part 1, section 4.1 and a null `payload`.

| Code | Retryable | When | Operations |
|---|---|---|---|
| `INVALID_LISTING` | false | A required field is missing, an image or logo URL is not `https://`, or the room has no image. At PMS-API-11, `roomId`, `listingVersion` or `reason` is missing or not valid. At both operations, also: the message key is not the `roomId`, the envelope `type` names another type than the operation's (`SharedListing`, `ListingWithdrawal`), or `source` (`PP`) or `replyTo` (the `.response` topic of the operation) is missing or wrong. `error.message` names the field | PMS-API-10, PMS-API-11 |
| `STALE_LISTING_VERSION` | false | The PMS already holds a listing, or a withdrawal marker of the same squad, with the same or a higher `listingVersion` (section 6) | PMS-API-10, PMS-API-11 |
| `LISTING_ID_CONFLICT` | false | The `roomId` or `providerId` is already held for another squad (sections 6.1 and 6.2) | PMS-API-10, PMS-API-11 |
| `SUBSCRIPTION_INACTIVE` | false | `subscriptionValidTo` has passed (listings), or the owning Provider Portal's subscription has ended before a new quote or a first write of a create. On a resend of a create that Booking Relay already forwarded, final only with `details.keyClosed` `true`; otherwise bare (section 3) | PMS-API-10, PMS-API-12, PMS-API-13 |
| `LISTING_NOT_PUBLISHED` | false | The room is not shared by the owning Provider Portal | PMS-API-12, PMS-API-13 |
| `ROOM_NOT_FOUND` | false | Unknown `roomId` on a quote. A withdrawal of an unknown room is accepted and stored as a marker (section 6.2) | PMS-API-12 |
| `INVALID_DATE_RANGE`, `INVALID_QUANTITY` | false | As PP-API-06 | PMS-API-12 |
| `NOT_ENOUGH_ROOMS` | false | Fewer free rooms than `quantity`, at the quote or when the booking arrives | PMS-API-12, PMS-API-13 |
| `QUOTE_NOT_FOUND`, `QUOTE_EXPIRED`, `QUOTE_MISMATCH` | false | As part 2, section 11, redefined by part 4, section 9. `QUOTE_EXPIRED` when the payment came after `expiresAt`, or an unused payment was already recovered. `QUOTE_MISMATCH` also answers a quote: a different request under the same `orderId`, or `PREVIOUS_ORDER_PAID` | PMS-API-13; `QUOTE_MISMATCH` also PMS-API-12 |
| `QUANTITY_EXCEEDS_GUESTS`, `PAYMENT_NOT_COMPLETED`, `PAYMENT_AMOUNT_MISMATCH` | false | As part 2, section 11, redefined by part 4, section 9 | PMS-API-13 |
| `INVALID_REQUEST`, `QUOTE_SUPERSEDED`, `CANCELLATION_NOT_ALLOWED` | false | New in part 4, section 9. `INVALID_REQUEST` at the quote, the create and the cancellation, and at the rating request (section 11); `QUOTE_SUPERSEDED` only at the create; `CANCELLATION_NOT_ALLOWED` at the cancellation | PMS-API-12, PMS-API-13, PMS-API-14, PMS-API-16 |
| `BOOKING_NOT_FOUND` | false | No booking for this `pmsBookingId`. Final only with `details.keyClosed` `true`: on a create the key is closed (section 8), on a cancel the cancellation is recorded and bars any later create (section 9). Without the flag the create or the cancellation stays pending | PMS-API-13, PMS-API-14 |
| `BOOKING_IN_PROGRESS` | true | A cancellation arrives while the create of that key is still running | PMS-API-14 |
| `BOOKING_ENDED` | false | The stay has ended in the branch's time zone (not for a `PENDING_APPROVAL` booking of Squad 4, section 16.2) | PMS-API-14 |
| `BOOKING_UNAVAILABLE` | true | The owning Provider Portal has no result within its time budget. For a create or a cancel, Booking Relay treats it as no answer and reconciles; it never turns it into `FAILED`. The owner also answers it itself in the cases of part 4, sections 3 and 4 | PMS-API-12 to PMS-API-14 |

**Codes towards the Customer Portal.** Booking Relay passes these codes on to the Customer Portal as part 2, section 11 lists them, except `LISTING_NOT_PUBLISHED` and `SUBSCRIPTION_INACTIVE`, which it sends as `ROOM_NOT_FOUND`, and this leg's `BOOKING_NOT_FOUND` and `BOOKING_IN_PROGRESS`, which it never passes on (section 8, part 2, section 7).

## 14. Open points for Squad 10

1. Squad 10 confirms or changes the topic names, keys, creators and access of section 4.2, the operation IDs PMS-API-10 to PMS-API-16, and the type names of section 4.1 and section 5.
2. **Answered for M1** ([`Quang6574` on PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11#issuecomment-7305397926)): Squad 10's replies are bare for M1, for a create miss (section 8), a cancellation that arrives before the create (section 9) and a refusal to a resend (section 3). Booking Relay keeps reconciling, and the requester refunds nothing. The owner refunds only an unused payment (part 4, section 5). Still open after M1: whether Team 20 will store closed keys durably and send `details.keyClosed` `true`.
3. Squad 10's Provider Portal team, which builds Listing Publication, confirms section 6: whole records with `listingVersion`, `pmsListingId` stable for the room, one squad per `roomId` and `providerId`, the withdrawal marker for a room that is not known yet, which does not hold the `roomId` for its squad (section 6.2), and the errors `INVALID_LISTING`, `STALE_LISTING_VERSION`, `LISTING_ID_CONFLICT` and `SUBSCRIPTION_INACTIVE`. Squad 9 keeps a minimal Listing Publication in its mock if the module is not ready (PMS plan, fallback).
4. Squad 10 confirms the decision message of section 10 and the rating request and response of section 11 (one summary per provider and partner squad, asked when the Provider Portal shows it).
5. Squad 10 confirms the renewal of section 12: payment in the last 30 days, the next year starting the day after, the rooms published again with the new `subscriptionValidTo`.

The open points for Squad 4 are in [[design-rationales/01-pms-plan#13. Squad 4 joins with its Provider Portal|PMS plan section 13]].

## 15. Alternatives considered

| Alternative | Why not chosen |
|---|---|
| Send only the changed fields of a room | The PMS would merge fields, and a lost or late message would leave a wrong record. A whole record with a version needs no merge, and an older version is ignored |
| The PMS keeps availability for a stay | The owning Provider Portal is the only source of free rooms; a copy in the PMS would sell rooms that are gone. The quote and the create check the rooms at the owner (PM6) |
| Booking Relay treats every `BOOKING_NOT_FOUND` after the deadline as final | A Provider Portal whose clock is outside the tolerance, or whose create is still running, could still book a room for a customer who was refunded (part 2, section 7) |
| Booking Relay keeps a list of which squad gives the guarantee | The guarantee depends on how each Provider Portal stores keys and may change; a flag in the reply (`keyClosed`) travels with each answer and needs no configuration in the PMS |
| A rating summary per room | Reviews are about a provider, not a room (D18-2) |
| Rating Sharing pushes a snapshot of the summary to every Provider Portal | Each Provider Portal would store a copy that goes stale, and a push needs every portal to be online. When the Provider Portal asks as it shows the rating, it keeps no copy and always reads the latest summary that Rating Sharing holds |

## 16. Squad 4: the payment messages of its Provider Portal

Squad 4 wrote this section for the quote request, the cancellation answer and the refund outcome of its own Provider Portal (message 63, 15 December 2026). It adds to the rules of part 2 (sections 6 to 9) and part 4, and changes none. Squad 9 and Squad 10 follow the same rules and use their own gateway. In the examples Squad 9's Customer Portal is the requester and `SQUAD-4` is the owner. All identifiers are illustrative.

### 16.1 What is specific to Stripe

| Subject | Squad 4's Provider Portal |
|---|---|
| Payment page | `https://checkout.stripe.com`, in test and in production (part 4, section 8) |
| A session is paid | `payment_status` `paid` of the Checkout Session, read together with the status of its PaymentIntent. A session that is `complete` is not enough, and a PaymentIntent that is `processing` keeps the answer `PREVIOUS_SESSION_NOT_CLOSED` (quote) or `BOOKING_UNAVAILABLE` (create) |
| Idempotency of a refund | The refund operation key is sent as `Idempotency-Key` and copied into the metadata of the refund. Stripe keeps a key for at least 24 hours, so the owner repeats a refund order with the same key and parameters only within 24 hours of the first call. After that it looks the refund up and reconciles (part 4, section 6) |
| Lookup after a lost reply | By the refund ID when it is known. Otherwise it lists the refunds of the original payment and matches the operation key, the amount and the currency |

How the `failure_reason` of a Stripe refund maps to the `failureReason` of part 4, section 6:

| Verified Stripe failure | `failureReason` |
|---|---|
| `lost_or_stolen_card`, `expired_or_canceled_card` | `CARD_UNUSABLE` |
| `insufficient_funds` | `INSUFFICIENT_FUNDS` |
| `declined` | `GATEWAY_DECLINED` |
| An outage that prevented the creation of the refund on every attempt, and the owner stopped trying | `GATEWAY_UNAVAILABLE` |
| `merchant_request`, `charge_for_pending_refund_disputed`, `unknown`, and any other verified failure | `OTHER` |

One timeout or one empty lookup is not a failure. `GATEWAY_UNAVAILABLE` needs an outage on every attempt (part 4, section 6).

### 16.2 Decisions on a cancellation

| State of the order at the owner | Answer | Refund |
|---|---|---|
| A final result is already stored | The stored result, with the current `correlationId` | The stored refund, never a second one |
| `PENDING_APPROVAL` | `OK`, `CANCELLED`, at any time, also after the last day of the stay (a pending booking does not expire at Squad 4, and the customer never got the service) | The full amount, `REFUND_PENDING` |
| `CONFIRMED`, `requestedAt` before check-in | `OK`, `CANCELLED`, even when the message arrives after check-in | The full amount, `REFUND_PENDING` |
| `CONFIRMED`, `requestedAt` at or after check-in | `CANCELLATION_NOT_ALLOWED`, `denyReason` `PAST_CHECKIN` | None, `refund` null |
| Another state that cannot be cancelled, including a rejected booking | `CANCELLATION_NOT_ALLOWED`, `denyReason` `INVALID_STATUS` | None. An earlier refund stays |
| `CONFIRMED`, and the last day of the stay has passed | `BOOKING_ENDED` (before the two refusals above) | None |
| The create is still running | `BOOKING_IN_PROGRESS`, `retryable` true | None from this request |
| No booking, and the key is closed by this cancellation | `BOOKING_NOT_FOUND`, `details.keyClosed` true, `refund` null | A late payment is recovered on its own (part 4, section 5) |

### 16.3 Examples

**The replacement is refused because the earlier order was paid** (`pms.reservation.quote.response`, key `roomId`). Part 4, section 3 says what the requester does next.

```json
{
  "messageId": "fc5a021d-1bdc-4d1e-8545-000000000003",
  "correlationId": "a19b0000-33e0-4000-8641-000000000001",
  "type": "Quote",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-12-15T09:12:03Z",
  "status": "ERROR",
  "error": {
    "code": "QUOTE_MISMATCH",
    "message": "The previous order was paid.",
    "retryable": false,
    "details": { "reason": "PREVIOUS_ORDER_PAID" }
  },
  "payload": null
}
```

**A cancellation at or after check-in is refused** (`pms.reservation.cancel.response`, key `pmsBookingId`):

```json
{
  "messageId": "fc5a021d-1bdc-4d1e-8545-000000000007",
  "correlationId": "a19b0000-33e0-4000-8641-000000000004",
  "type": "PartnerBooking",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-12-15T09:14:03Z",
  "status": "ERROR",
  "error": {
    "code": "CANCELLATION_NOT_ALLOWED",
    "message": "The cancellation was requested at or after check-in.",
    "retryable": false,
    "details": {
      "pmsBookingId": "pms-order-107",
      "denyReason": "PAST_CHECKIN",
      "refund": null
    }
  },
  "payload": null
}
```

**The refund of an unused payment** (`pms.reservation.payment.outcome`, key `orderId`). No create arrived, so no booking used the payment. The quote expired at 09:15 and the customer had paid at 09:12, so the refund starts at 09:20 (part 4, R2). Version 1:

```json
{
  "messageId": "fc5a021d-1bdc-4d1e-8545-000000000009",
  "correlationId": "a19b0000-33e0-4000-8641-000000000005",
  "type": "PartnerPaymentOutcomeChanged",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-4",
  "sentAt": "2026-12-15T09:20:01Z",
  "status": "OK",
  "payload": {
    "orderId": "4d1c7e90-3a52-4b86-9f0e-c2a8d5e1b673",
    "requestingSquadCode": "SQUAD-9",
    "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065",
    "version": 1,
    "paymentStatus": "REFUND_PENDING",
    "reason": "UNUSED_PAYMENT_RECOVERED",
    "amount": { "currency": "USD", "value": "480.00" },
    "occurredAt": "2026-12-15T09:20:00Z"
  }
}
```

Version 2, when the owner has verified the full refund at 09:21 (the same fields, with a new `messageId`, `sentAt`, `version`, `paymentStatus` and `occurredAt`):

```json
{
  "messageId": "fc5a021d-1bdc-4d1e-8545-000000000010",
  "correlationId": "a19b0000-33e0-4000-8641-000000000005",
  "type": "PartnerPaymentOutcomeChanged",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-4",
  "sentAt": "2026-12-15T09:21:01Z",
  "status": "OK",
  "payload": {
    "orderId": "4d1c7e90-3a52-4b86-9f0e-c2a8d5e1b673",
    "requestingSquadCode": "SQUAD-9",
    "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065",
    "version": 2,
    "paymentStatus": "REFUNDED",
    "reason": "UNUSED_PAYMENT_RECOVERED",
    "amount": { "currency": "USD", "value": "480.00" },
    "occurredAt": "2026-12-15T09:21:00Z"
  }
}
```

Version 3, only when the owner has verified that Stripe later failed that same refund (`failureReason` `CARD_UNUSABLE`). The booking result and the closed key do not change:

```json
{
  "messageId": "fc5a021d-1bdc-4d1e-8545-000000000011",
  "correlationId": "a19b0000-33e0-4000-8641-000000000005",
  "type": "PartnerPaymentOutcomeChanged",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-4",
  "sentAt": "2026-12-15T09:25:01Z",
  "status": "OK",
  "payload": {
    "orderId": "4d1c7e90-3a52-4b86-9f0e-c2a8d5e1b673",
    "requestingSquadCode": "SQUAD-9",
    "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065",
    "version": 3,
    "paymentStatus": "REFUND_FAILED",
    "reason": "UNUSED_PAYMENT_RECOVERED",
    "failureReason": "CARD_UNUSABLE",
    "amount": { "currency": "USD", "value": "480.00" },
    "occurredAt": "2026-12-15T09:25:00Z"
  }
}
```

## 🔗 Liên kết kiến thức
- [[technical-documents/pms-contract/00-index|PMS Contract]]
- [[technical-documents/pms-contract/01-search-operations|Part 1, search operations]]
- [[technical-documents/pms-contract/02-booking-operations|Part 2, booking operations]]
- [[design-rationales/01-pms-plan|PMS Plan]]
- [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]]
