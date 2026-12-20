---
tags: [api-contract, pms, kafka, rating, milestone-2]
aliases: [PMS Contract Ratings, PMS rating operations, Rating Sharing contract]
status: proposed
created: 2026-12-17
---
# PMS contract, part 5: rating operations (draft 0.1)

> [!abstract] Summary
> The Ratings part of the PMS contract: the Kafka messages between the PMS module Rating Sharing and the Customer Portals of Squad 9 and Squad 10. Each Customer Portal keeps the reviews that its own customers wrote, about providers of every squad, and calculates their summary. Rating Sharing asks each of these source portals for summaries and uses the latest one for at most 24 hours. It passes review texts on and stores none. A Customer Portal asks Rating Sharing for the ratings and reviews that customers of the other squad wrote. Team 18 and Team 19 agreed on these directions in messages 31 and 32 (15 December 2026). Team 18 wrote the messages, and every field and topic stays **Proposed by Squad 9** until Team 19 confirms it.

**Điều hướng:** ⬆ [[technical-documents/pms-contract/00-index|PMS Contract]] · [[design-rationales/01-pms-plan|PMS Plan]] · [[AGENTS|Project Rules]]

## 1. Scope and sources

| Item | Value |
|---|---|
| Part | Ratings and reviews between the PMS module Rating Sharing and the Customer Portals |
| Written by | Squad 9, Team 18 (Customer Portal). Team 19 (Squad 10, Customer Portal) builds Rating Sharing (PM3) |
| Source portals | The Customer Portals of Squad 9 and Squad 10. In Squad 9 this is Review Service (Team 18 K57). Squad 4 has no Customer Portal in the PMS (PM14), so it is never a source |
| Level | Ultimo, Kafka only (BE-U09). There is no REST version |
| Not in this part | The Provider Portal leg `pms.rating.request` and `pms.rating.response` (PMS-API-16, part 3, section 11), which Team 17 wrote (PR #16) |

| Source | Text |
|---|---|
| Both SRSs, section 1 | "every room published for cross-platform sharing becomes visible and bookable on both platforms, with associated customer ratings and reviews available across the partnered platforms" |
| Lecturer, Project Discussion, thread 18, 8 December 2026 | "to get the full grade, the ratings and reviews must be displayed to the customers of another platform as well" |
| Lecturer, Project Discussion, thread 10, 30 November 2026 | "the ratings and comments are managed by CP" |
| Message 31 (Team 18) and message 32 (Team 19), 15 December 2026 | Who keeps and calculates the reviews, review texts passed on without storing them, 10 reviews per page with the newest first, the combined rating, 10 minutes, 24 hours, and a missing source that never counts as zero reviews |
| Squad 9's contract 1.0.0, CP-API-02 and CP-API-03 | The types that this part reuses, and the calculation rules of a summary |

## 2. Operations

| ID | Operation | Asks | Answers | Topics |
|---|---|---|---|---|
| PMS-API-17 | Rating summaries from a source portal | PMS, Rating Sharing | Source Customer Portal | `pms.rating.summaries.request` and `.response` |
| PMS-API-18 | Reviews from a source portal | PMS, Rating Sharing | Source Customer Portal | `pms.rating.reviews.request` and `.response` |
| PMS-API-19 | Rating summaries written on the other platforms | Customer Portal | PMS, Rating Sharing | `pms.rating.partner-summaries.request` and `.response` |
| PMS-API-20 | Reviews written on another platform | Customer Portal | PMS, Rating Sharing | `pms.rating.partner-reviews.request` and `.response` |

PMS-API-17 and PMS-API-18 are the **source leg**. PMS-API-19 and PMS-API-20 are the **requester leg**. A Customer Portal takes part in both: it answers on the first and asks on the second.

**Why the requester leg has its own topics.** Message 31 named `pms.rating.reviews` for both legs. Both legs run on the same broker, so on Squad 9's broker the PMS and Review Service would each write to and read from the same request topic, and each would read its own requests. Part 2 and part 3 separate their two legs in the same way (`pms.booking.*` and `pms.reservation.*`).

## 3. Rules

### 3.1 Who keeps a review

A customer writes the review on the Customer Portal where they booked. That portal checks that the customer stayed, stores the review and calculates the summary of its own customers' reviews, whichever squad owns the provider. No review is copied to another Customer Portal, and no message of the PMS asks whether a customer stayed.

Example, hotel A of Squad 10:

| Customer | Books and reviews on | Row of hotel A | Calculated by |
|---|---|---|---|
| Linh and other customers of Squad 9 | Customer Portal of Squad 9 | `SQUAD-9`: 4.0 from 10 reviews | Customer Portal of Squad 9 |
| Minh and other customers of Squad 10 | Customer Portal of Squad 10 | `SQUAD-10`: 4.6 from 30 reviews | Customer Portal of Squad 10 |

A provider of Squad 4 has the same two rows, `SQUAD-9` and `SQUAD-10`. Reviews that Squad 4's own customers write on Squad 4's Customer Portal do not enter the PMS.

### 3.2 The copy in Rating Sharing

- Rating Sharing stores one summary for each pair of `providerId` and `partnerSquadCode`, the squad whose customers wrote the reviews: `overallAverage`, `reviewCount` and `asOf`. It stores no review.
- `asOf` is the time when the source portal calculated the values, not the time of the last review. Rating Sharing never changes it. A summary with an older `asOf` never replaces a newer one.
- **Refresh after 10 minutes.** Rating Sharing asks a source again only when someone needs the summary and the stored one is missing or its `asOf` is more than 10 minutes old. Nothing is sent when a review changes. Several readers who need the same summary at the same time share one request to the source.
- **Use for at most 24 hours.** When the source does not answer, Rating Sharing goes on using the stored summary until its `asOf` is 24 hours old. After that the source counts as missing.

### 3.3 Missing source and zero reviews

A source is **missing** for a provider when Rating Sharing holds no summary from it that is at most 24 hours old. A missing source is listed in `missingSources` and **never counts as zero reviews**. A source that counted no review gives a row with `overallAverage` null and `reviewCount` 0.

For each shared provider, every source portal that a question covers is therefore in exactly one place: it has a row, or it is in `missingSources`.

| State | What a portal shows |
|---|---|
| Every source counted zero reviews | "No reviews yet", never zero stars |
| Some sources have a row and another one is missing | The rating from the rows it has, and that some ratings are not available. If the rows count zero reviews, only that some ratings are not available, not "No reviews yet" |
| Every source is missing | That ratings are not available now |

### 3.4 The combined rating

Every place that shows one rating for a provider combines the rows in the same way, so that a provider has the same rating on both platforms:

- `reviewCount` is the sum over the rows.
- `overallAverage` is the sum of `overallAverage × reviewCount` over the rows, divided by that sum. It is calculated in decimal arithmetic, not in binary floating point, and rounded half up to one decimal. It is null when the sum is 0.
- `asOf` is the oldest `asOf` of the rows.

| Row `SQUAD-9` of hotel A | Row `SQUAD-10` of hotel A | `overallAverage` | `reviewCount` | `missingSources` |
|---|---|---|---|---|
| 4.0 from 10 | 4.6 from 30 | 4.5 (4.45 rounded half up) | 40 | empty |
| 4.0 from 10 | missing | 4.0 | 10 | `SQUAD-10` |
| null from 0 | null from 0 | null | 0 | empty |
| null from 0 | missing | null | 0 | `SQUAD-10` |
| missing | missing | null | null | `SQUAD-9`, `SQUAD-10` |

Who combines:
- **Search results and provider details of another squad** (PMS-API-02 and PMS-API-03): Rating Sharing combines the rows of every source, the requesting squad included. The Customer Portal shows the result as it is.
- **A squad's own shared providers**: the Customer Portal combines its own current summary with the rows of PMS-API-19. It starts from its own average rounded to one decimal, as the PMS does. When the PMS does not answer, it shows its own customers' rating and that some ratings are not available.

When every refresh succeeds, the two platforms can differ for about 10 minutes after a new review, until the copy is refreshed. While a source does not answer, Rating Sharing may use a summary that is up to 24 hours old (section 3.2), so the two platforms can differ for up to 24 hours.

### 3.5 Review texts

- **The PMS passes reviews on and stores none.** It holds a page only while it forwards it. An edited review is therefore seen at the next question, and a deleted or hidden one is gone.
- A requester may cache a page for at most 60 seconds, the time that Squad 9 caches search pages (part 1, section 3).
- The creator of each of the two review response topics sets its retention to 1 hour, so that a deleted text does not stay on a broker for days.
- **Each page comes from one source**, newest first. A Customer Portal shows its own customers' reviews from its own database and asks the PMS for those of the other squad. If it wants one list, it merges the two by `createdAt`, because both are in the same order.
- A review text is written by a customer of another platform. The portal that shows it treats it as plain text and escapes it, and never renders it as HTML.

### 3.6 Public data only (BE-M05)

A review carries the score, the subcategory scores, the text, the dates and the display name that the source portal already shows in public. It never carries the customer's ID, email or phone, or the booking or order.

### 3.7 Which providers can be asked

PMS-API-19 and PMS-API-20 answer for a **shared provider**: one with at least one listing that is published and whose PMS subscription is active (part 1, section 3). When sharing ends, the PMS answers no more ratings or reviews for that provider. Each Customer Portal keeps the reviews that it holds.

## 4. Messages and topics

### 4.1 Envelope

Every message uses the envelope of part 1, section 4.1, with these values:

| Field | Source leg (PMS-API-17, PMS-API-18) | Requester leg (PMS-API-19, PMS-API-20) |
|---|---|---|
| `source` | `PMS` in a request, `CP` in a response | `CP` in a request, `PMS` in a response |
| `squadCode` | The squad of the source portal that is asked, which is the squad whose customers wrote the reviews. The response copies it | The squad that asks. The response copies it |
| `type` | `RatingSummariesRequest`, `RatingSummaries`, `ReviewsRequest`, `PublicReviewPage` | `PartnerRatingRequest`, `PartnerRatingSummaries`, `PartnerReviewsRequest`, `PublicReviewPage` |
| `correlationId` | PMS-API-17: a new ID, because one answer can serve several readers. PMS-API-18: the ID of the PMS-API-20 request that it serves (PM4) | A new ID for each question, the same on every resend |
| `version` | 1 | 1 |

### 4.2 Topics

Each topic exists on the brokers of Squad 9 and Squad 10. The PMS creates none of them on Squad 4's broker. The consumer creates the topic (rule 8.4 of Squad 9's contract), and every topic has 3 partitions.

| Topic | Producer | Consumer and creator | Key | Payload |
|---|---|---|---|---|
| `pms.rating.summaries.request` | PMS | Customer Portal | `correlationId` | `RatingSummariesRequest` |
| `pms.rating.summaries.response` | Customer Portal | PMS | `correlationId` | `RatingSummaries` |
| `pms.rating.reviews.request` | PMS | Customer Portal | `providerId` | `ReviewsRequest` |
| `pms.rating.reviews.response` | Customer Portal | PMS | `providerId` | `PublicReviewPage` |
| `pms.rating.partner-summaries.request` | Customer Portal | PMS | `correlationId` | `PartnerRatingRequest` |
| `pms.rating.partner-summaries.response` | PMS | Customer Portal | `correlationId` | `PartnerRatingSummaries` |
| `pms.rating.partner-reviews.request` | Customer Portal | PMS | `providerId` | `PartnerReviewsRequest` |
| `pms.rating.partner-reviews.response` | PMS | Customer Portal | `providerId` | `PublicReviewPage` |

**Access.** On each broker the PMS user of part 1, section 4.2 may write the topics that the table gives the PMS as producer, and create and read those that it consumes. The Customer Portal has the opposite rights. In Squad 9 only the user of Review Service has them. The PMS quota of part 1, section 4.4 includes these messages.

### 4.3 Timing and resends

| Who waits | For | How long |
|---|---|---|
| Customer Portal | PMS | Rule 8.3 of Squad 9's contract, as in part 1, section 4.3: 10 seconds for an answer, then resends after 2, 4 and 8 seconds. It may stop earlier |
| Rating Sharing | Source portal | 3 seconds, then one resend after 1 second and 3 more seconds: 7 seconds in total, as for a Provider Portal (PM5) |

- **Summaries (PMS-API-16 and PMS-API-19): Rating Sharing answers within about 3 seconds.** It answers at once when every summary it needs is at most 10 minutes old. Otherwise it asks the sources and answers when they have answered, or after 3 seconds with what it holds. This fits inside the 5 seconds that a Provider Portal waits. A later answer from the source still updates the copy for the next reader.
- **Search (part 1): Listing Search never waits for a source portal.** It answers with the stored summaries, and Rating Sharing refreshes the old or missing ones afterwards. The first search that finds a newly shared provider can therefore show its rating as not available.
- **Reviews (PMS-API-20): Rating Sharing has no copy**, so it waits the 7 seconds for the source and then answers `RATING_SOURCE_UNAVAILABLE`. This fits inside the requester's 10 seconds.
- These operations change nothing, so a responder may answer a resend by reading again instead of sending a stored answer, as for a search (part 1, section 4.3). There is no dead-letter topic.
- A requester never turns a timeout or an error into zero reviews or an empty list.

## 5. PMS-API-17 Rating summaries from a source portal

**Request** `RatingSummariesRequest`, as CP-API-02:

| Field | Type | Required | Rule |
|---|---|---|---|
| `providerIds` | array of string (UUID) | yes | 1 to 100 shared providers, of any squad, without duplicates |

**Response** `RatingSummaries`, as CP-API-02:

| Field | Type | Rule |
|---|---|---|
| `items` | array | One entry for each requested ID, in request order |
| `items[].providerId` | string (UUID) | |
| `items[].overallAverage` | number or null | Mean of the Overall scores of the active reviews, one decimal, rounded half up. Null when there is none |
| `items[].reviewCount` | integer | Number of active reviews by customers of this portal |
| `items[].asOf` | timestamp | When the source calculated the values |

- The source counts only the reviews of its own customers. It leaves out deleted reviews, and never adds rows that it got through PMS-API-19, because the same review would then count twice.
- A source that holds no review of a provider answers `reviewCount` 0. It does not check whether the provider exists.

Example, Rating Sharing asks the Customer Portal of Squad 9 about hotel A and about a provider without reviews:

```json
{
  "messageId": "b7d20c5e-8f41-4a96-9e3b-2c6a1d7f0e58",
  "correlationId": "3f9a6e12-5c8d-4b70-a1e4-7d0b2f8c9a36",
  "type": "RatingSummariesRequest",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-9",
  "replyTo": "pms.rating.summaries.response",
  "attempt": 1,
  "sentAt": "2026-12-28T09:24:00Z",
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
  "messageId": "e1c49b07-3a6d-4f28-8b5e-9d7f0a2c6e14",
  "correlationId": "3f9a6e12-5c8d-4b70-a1e4-7d0b2f8c9a36",
  "type": "RatingSummaries",
  "version": 1,
  "source": "CP",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-12-28T09:24:01Z",
  "status": "OK",
  "payload": {
    "items": [
      { "providerId": "0e8c4a62-7b1d-4f93-a5c6-3d2e9b8f1a47", "overallAverage": 4.0, "reviewCount": 10, "asOf": "2026-12-28T09:24:00Z" },
      { "providerId": "9a3f6d18-c4e2-4b70-8d15-6f1b7e0c3a92", "overallAverage": null, "reviewCount": 0, "asOf": "2026-12-28T09:24:00Z" }
    ]
  }
}
```

Errors: `INVALID_REQUEST`, `RATING_SOURCE_UNAVAILABLE` (section 10).

## 6. PMS-API-18 Reviews from a source portal

**Request** `ReviewsRequest`, as CP-API-03 with a smaller page:

| Field | Type | Required | Rule |
|---|---|---|---|
| `providerId` | string (UUID) | yes | A shared provider of any squad |
| `limit` | integer | no | 1 to 10, default 10 |
| `cursor` | string | no | Opaque value from `nextCursor` of the previous page |

**Response** `PublicReviewPage`:

| Field | Type | Rule |
|---|---|---|
| `items` | array | Active reviews by customers of this portal, newest first: by `createdAt`, then by `reviewId`, both descending. Empty when there is none |
| `items[].reviewId` | string (UUID) | Lets a reader drop a review that it already has. It identifies no customer |
| `items[].overall` | integer | 1 to 5, entered by the customer on its own (CP-RATING-S02) |
| `items[].subcategoryScores` | object or null | Keys `SERVICE`, `FRIENDLINESS` and `ROOM`, values 1 to 5 (CP-RATING-M01). Each score is optional on its own: the object holds only the keys that the customer scored, and it is null when the customer scored none. A missing score is never shown as zero |
| `items[].presetFeedback` | array | The preset feedback options that the customer chose (CP-RATING-M02), as the labels that the source shows in public. Empty when none was chosen. At most 6 items, at most 2 for each subcategory |
| `items[].presetFeedback[].subcategory` | string | `SERVICE`, `FRIENDLINESS` or `ROOM` |
| `items[].presetFeedback[].label` | string | The text of the option as the source shows it, 1 to 120 characters |
| `items[].comment` | string or null | At most 1,000 words (CP-RATING-S03) |
| `items[].reviewerName` | string | The display name that the source shows in public, `"Anonymous"` when there is none |
| `items[].createdAt` | timestamp | When the review was written |
| `items[].updatedAt` | timestamp | The last edit, equal to `createdAt` when never edited. An edit does not move the review in the list |
| `nextCursor` | string or null | Null on the last page |

- A page can hold fewer than `limit` items while `nextCursor` is not null, so that long texts keep the message below Kafka's default limit of 1 MB.
- **Preset feedback is sent as labels, not as IDs** (CP-RATING-M02, `selectedOptionIds` in CP-API-03). Each Customer Portal has its own list of options and IDs, so an ID of one portal means nothing on the other. The source sends the label and the subcategory of each chosen option, and the portal that shows them treats each label as plain text, as it does a comment (section 3.5). A review with preset feedback and no comment keeps its feedback.

The example of section 8 shows the payload.

Errors: `INVALID_REQUEST`, `INVALID_CURSOR`, `RATING_SOURCE_UNAVAILABLE` (section 10).

## 7. PMS-API-19 Rating summaries written on the other platforms

A Customer Portal asks for the rows that the other source portals gave its providers, to show the combined rating of section 3.4. The payloads have the fields of PMS-API-16 (part 3, section 11), so Rating Sharing can serve both with the same code. Two rules differ: the squad that asks gets no row of its own, and a provider that is not shared is not an error.

**Request** `PartnerRatingRequest`:

| Field | Type | Required | Rule |
|---|---|---|---|
| `providerIds` | array of string (UUID) | yes | 1 to 100 providers, without duplicates |

**Response** `PartnerRatingSummaries`:

| Field | Type | Rule |
|---|---|---|
| `summaries` | array | One row for each shared provider and source whose summary is at most 24 hours old |
| `summaries[].providerId` | string (UUID) | |
| `summaries[].partnerSquadCode` | string | The squad whose customers wrote the reviews. Never the squad that asks, because it has its own reviews |
| `summaries[].overallAverage` | number or null | As PMS-API-17 |
| `summaries[].reviewCount` | integer | As PMS-API-17 |
| `summaries[].asOf` | timestamp | As the source sent it |
| `missingSources` | array | `providerId` and `partnerSquadCode` of each missing source (section 3.3). Empty when none is missing |

**A provider that is not shared is left out of both arrays.** A Customer Portal does not know which of its squad's providers are shared, so it may send every provider of a page. For such a provider it shows its own customers' rating and nothing about missing ratings.

Example, the Customer Portal of Squad 9 asks about three of its own providers. Hotel B (`6b1e…`) is shared. `c2f7…` is shared, but the Customer Portal of Squad 10 has not answered for it. `84b1…` is not shared.

```json
{
  "messageId": "5d8e2f61-0b7a-4c93-b2d4-6a1f9e3c7085",
  "correlationId": "a60c3d97-1e5b-4f82-9c7a-0d4b8e2f6135",
  "type": "PartnerRatingRequest",
  "version": 1,
  "source": "CP",
  "squadCode": "SQUAD-9",
  "replyTo": "pms.rating.partner-summaries.response",
  "attempt": 1,
  "sentAt": "2026-12-28T09:30:00Z",
  "payload": {
    "providerIds": [
      "6b1e4d8a-2c9f-4a57-8e30-d5f7a0c3b924",
      "c2f7a951-6d3e-4b08-a4c1-9e8b0d5f7263",
      "84b1d3e7-9f0a-4c62-b5d8-1a7e6c2f4093"
    ]
  }
}
```

```json
{
  "messageId": "f4a90b3c-7e25-4d1f-8c68-3b5e0d9a2f71",
  "correlationId": "a60c3d97-1e5b-4f82-9c7a-0d4b8e2f6135",
  "type": "PartnerRatingSummaries",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-12-28T09:30:03Z",
  "status": "OK",
  "payload": {
    "summaries": [
      { "providerId": "6b1e4d8a-2c9f-4a57-8e30-d5f7a0c3b924", "partnerSquadCode": "SQUAD-10", "overallAverage": 4.8, "reviewCount": 5, "asOf": "2026-12-28T09:26:00Z" }
    ],
    "missingSources": [
      { "providerId": "c2f7a951-6d3e-4b08-a4c1-9e8b0d5f7263", "partnerSquadCode": "SQUAD-10" }
    ]
  }
}
```

Squad 9's own customers gave hotel B 4.2 from 20 reviews. The Customer Portal of Squad 9 shows (4.2 × 20 + 4.8 × 5) ÷ 25 = 4.32, so 4.3 from 25 reviews.

Errors: `INVALID_REQUEST`, `RATING_UNAVAILABLE` (section 10). A source that does not answer is in `missingSources` and is not an error.

## 8. PMS-API-20 Reviews written on another platform

**Request** `PartnerReviewsRequest`:

| Field | Type | Required | Rule |
|---|---|---|---|
| `providerId` | string (UUID) | yes | A shared provider, of the requesting squad or of another squad |
| `partnerSquadCode` | string | yes | The source portal to read: `SQUAD-9` or `SQUAD-10`, not the squad that asks |
| `limit` | integer | no | 1 to 10, default 10 |
| `cursor` | string | no | Opaque value from `nextCursor` of the previous page, with the same `providerId` and `partnerSquadCode` |

**Response** `PublicReviewPage` (section 6). Rating Sharing sends `providerId`, `limit` and `cursor` to the source with PMS-API-18 and returns its payload unchanged, or its error with the same code.

Example: Linh opens hotel A of Squad 10 on the Customer Portal of Squad 9, which asks for the reviews by customers of Squad 10.

```json
{
  "messageId": "2a7c5f90-4e1b-4d38-96a2-8f0d3b6e1c57",
  "correlationId": "d93b0e74-8a2f-4c65-b7e1-5c9f1a3d6028",
  "type": "PartnerReviewsRequest",
  "version": 1,
  "source": "CP",
  "squadCode": "SQUAD-9",
  "replyTo": "pms.rating.partner-reviews.response",
  "attempt": 1,
  "sentAt": "2026-12-28T10:00:00Z",
  "payload": {
    "providerId": "0e8c4a62-7b1d-4f93-a5c6-3d2e9b8f1a47",
    "partnerSquadCode": "SQUAD-10",
    "limit": 10
  }
}
```

```json
{
  "messageId": "91e6d4b8-3f0c-4a7d-8e52-c7a0b9f1d364",
  "correlationId": "d93b0e74-8a2f-4c65-b7e1-5c9f1a3d6028",
  "type": "PublicReviewPage",
  "version": 1,
  "source": "PMS",
  "squadCode": "SQUAD-9",
  "sentAt": "2026-12-28T10:00:01Z",
  "status": "OK",
  "payload": {
    "items": [
      {
        "reviewId": "5e2a8c4f-9b1d-4e7a-b3c6-8f0d2a5e9c17",
        "overall": 5,
        "subcategoryScores": { "SERVICE": 5, "FRIENDLINESS": 5, "ROOM": 4 },
        "comment": "Great stay. Clean rooms, friendly staff and a convenient location by the river.",
        "reviewerName": "Minh T.",
        "createdAt": "2026-12-25T10:12:00Z",
        "updatedAt": "2026-12-25T10:12:00Z",
        "presetFeedback": [
          { "subcategory": "SERVICE", "label": "Quick check-in" }
        ]
      },
      {
        "reviewId": "b74d1e3a-6c2f-4a85-9e0b-1d7f3c8a5e62",
        "overall": 4,
        "subcategoryScores": { "SERVICE": 5 },
        "comment": null,
        "reviewerName": "Anonymous",
        "createdAt": "2026-12-24T18:40:00Z",
        "updatedAt": "2026-12-24T18:40:00Z",
        "presetFeedback": [
          { "subcategory": "SERVICE", "label": "Staff were helpful" },
          { "subcategory": "SERVICE", "label": "Quick check-in" }
        ]
      }
    ],
    "nextCursor": null
  }
}
```

Errors: `INVALID_REQUEST`, `INVALID_CURSOR`, `PROVIDER_NOT_FOUND`, `RATING_SOURCE_UNAVAILABLE`, `RATING_UNAVAILABLE` (section 10).

## 9. What the other parts take from here

| Part | What follows from this part |
|---|---|
| Part 1, `RatingSummary` in PMS-API-02 and PMS-API-03 | The combined rating of section 3.4, with the added field `missingSources` (squad codes). `reviewCount` and `asOf` are null when every source is missing. This answers open point 7 of part 1 |
| Part 3, PMS-API-16 | The rows of section 3.2 for the provider, one for each source, the squad of the Provider Portal included, and `missingSources` of section 3.3. Rating Sharing answers within about 3 seconds (section 4.3). The payload of part 3 does not change. Part 3, section 11 links to sections 3.2 and 3.3 and is no longer provisional |

## 10. Errors

Every error is a response with `status` `ERROR`, the `error` object and a null `payload`, as in part 1, section 11.

| Code | Retryable | When | Operations |
|---|---|---|---|
| `INVALID_REQUEST` | false | `providerIds` is empty, has more than 100 entries or holds a value that is not a UUID; `providerId` is missing or not a UUID; `limit` is out of range; `partnerSquadCode` is missing, is the squad that asks, or is a squad without a Customer Portal in the PMS. Parts 2 and 3 use the same code | All |
| `INVALID_CURSOR` | false | `cursor` was not issued by the source, or was issued for another `providerId` | PMS-API-18, PMS-API-20 |
| `PROVIDER_NOT_FOUND` | false | The provider is unknown to the PMS or not shared (section 3.7) | PMS-API-20 |
| `RATING_SOURCE_UNAVAILABLE` | true | PMS-API-17 and PMS-API-18: the source portal cannot read its reviews. PMS-API-20: the source did not answer within 7 seconds or sent this error, and `details.partnerSquadCode` names it | PMS-API-17, PMS-API-18, PMS-API-20 |
| `RATING_UNAVAILABLE` | true | The PMS cannot read its database | PMS-API-19, PMS-API-20 |

## 11. Test cases for both squads

| # | Case | Expected |
|---|---|---|
| 1 | Hotel A has 4.0 from 10 on Squad 9 and 4.6 from 30 on Squad 10 | Both platforms show 4.5 from 40 reviews |
| 2 | Both sources count zero reviews | "No reviews yet" on both platforms, and `missingSources` is empty |
| 3 | The Customer Portal of Squad 10 is stopped, and its summary in the PMS is 2 hours old | The row is still used with its own `asOf`, and `missingSources` is empty |
| 4 | As case 3, with a summary that is 25 hours old | `SQUAD-10` is in `missingSources`, and no portal shows its count as zero |
| 5 | An answer with `asOf` 09:24 reaches the PMS after one with `asOf` 09:30 | The summary of 09:30 stays |
| 6 | Minh edits a review, then deletes it | Squad 9 shows the new text, then no longer shows the review, within 60 seconds each time |
| 7 | A review is added between page 1 and page 2 | Page 2 repeats no review and skips none of the older ones |
| 8 | The Customer Portal of Squad 10 is stopped, and Squad 9 asks for its reviews | `RATING_SOURCE_UNAVAILABLE` after about 7 seconds. Squad 9 shows its own reviews and that the others are not available |
| 9 | A review text or a preset label contains `<script>` | It is shown as text |
| 10 | A PMS-API-19 request mixes shared and unshared providers | The unshared ones are in neither array, and the status is `OK` |
| 11 | Minh chooses two Service options and writes no comment | The other platform shows the review with its two labels under Service |

## 12. Open points

Messages 31 and 32 agreed on the directions. The points below are new in this draft.

1. **Team 19:** the topics `pms.rating.partner-summaries.*` and `pms.rating.partner-reviews.*` for the requester leg, instead of one `pms.rating.reviews` for both legs (section 2).
2. **Team 19:** `reviewCount` and `asOf` are null when every source is missing, and `missingSources` is added to `RatingSummary` of part 1 (section 9).
3. **Team 19:** the fields of a review (section 6). `subcategoryScores` answers Team 19's question M7a of 16 December 2026. `reviewId` and `updatedAt` come from CP-API-03 and were not in message 31. Preset feedback is sent as labels with their subcategory, and each subcategory score is optional on its own, as Team 19 asked in its review of 17 December 2026.
4. **Team 19:** the waiting times of Rating Sharing (3 seconds for summaries, 7 seconds for reviews), the cache of at most 60 seconds and the retention of 1 hour on the review response topics.
5. **Team 19:** rounding half up in decimal arithmetic in both Customer Portals and in Rating Sharing (section 3.4).
6. **Team 17:** PR #16 already dropped the sentence that a provider with no row and no entry in `missingSources` shows "No reviews yet", which section 3.3 rules out. This part removes the note that part 3, section 11 is provisional and links it to sections 3.2 and 3.3, as Team 19 asked when it approved this part on 18 December 2026. Team 17 to confirm.

## 13. Alternatives considered

| Point | Rejected option | Why |
|---|---|---|
| Who calculates | The Customer Portal of the squad that owns the provider (PM8 before this part) | It would need the reviews of the other squad's customers copied to it, and it cannot check that they stayed |
| Refresh | Each source sends a summary whenever a review changes | More messages, and the Provider Portal SRS asks for ratings on request (PP-RATING-U02) |
| Review texts | The PMS keeps a copy | An edited or deleted review would stay visible until the copy is refreshed |
| Review texts | The PMS merges the pages of every source into one list | It would need a cursor for each source in every page, and one slow source would hold up the list, while each portal already has its own customers' reviews |
| Missing source | A count of zero, or no sign at all | Team 19 asked on 30 November 2026 to "distinguish 'no summary received' from a verified zero" (part 1, section 3) |
| Combined average | Each source also sends the exact sum of its scores | Changes the type of CP-API-02 for a difference of at most 0.1 in the number shown |
| Own shared providers | Each platform shows only its own customers' rating | The same provider would have a different rating on each platform |

## 🔗 Liên kết kiến thức
- [[technical-documents/pms-contract/00-index|PMS Contract]]
- [[technical-documents/pms-contract/01-search-operations|Part 1, search]]
- [[technical-documents/pms-contract/03-provider-portal-operations|Part 3, Provider Portal operations (PMS-API-16)]]
- [[design-rationales/01-pms-plan|PMS Plan, PM8 and PM15]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/31-team-18-ratings-to-team-19|Message 31, Team 18 to Team 19]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/32-team-19-ratings-answer|Message 32, Team 19's answer]]
- [Squad 9 API contract 1.0.0, ratings and reviews (CP-API-01 to CP-API-03)](https://github.com/RMIT-Squad-9-System-Architecture/squad-9-room-scanner-api-contract/blob/main/cp-provided/01-ratings-reviews.md)
