---
id: D06
tags: [technical-documents, kafka, integration, pps]
aliases: [PP Kafka Message Catalog, Danh mục message Kafka PP]
status: approved
---
# Danh mục message Kafka nội bộ Provider Portal

> [!abstract] Phạm vi
> Danh mục D06 mô tả 14 topic nghiệp vụ `pp.*`, 14 topic DLT tương ứng, schema envelope v1 và JSON cho từng kiểu message. Bảng cấu hình và payload là đề xuất chờ team duyệt. Kafka dùng chung broker với CP trên Máy 4. Contract `rs.*` theo bản pin `5e71144`, còn wire schema ngoài biên `pms.*` do S1-16/D18 phối hợp chốt.

**Điều hướng:** ⬆ [[technical-documents/external-systems/00-index|External Systems]] · [[sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/d06-messaging-integration/00-index|D06]] · [[sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/03-pending-questions/00-index|Pending Questions]]

## 1. Catalog topic và quyền đọc/ghi

Owner phụ trách schema và quản trị cấu hình topic. Producer trong bảng có quyền `Write/Describe`. Consumer có quyền `Read/Describe` trên topic và quyền `Read` trên group tương ứng. Mỗi service dùng một principal `pp-account`, `pp-catalogue`, `pp-search`, `pp-booking`, `pp-rating`, `pp-event` hoặc `pp-pms`. Operator quản trị broker cấp topic/ACL. `pp-admin` là danh tính vận hành DLT, điều tra, giữ audit và yêu cầu publisher hợp lệ phát lại. Các grant tập trung ở walkthrough D06.

| Topic | Owner | Producer | Consumer và group | Key | Partition | Cleanup và retention đề xuất | DLT | Payload và truy vết |
|---|---|---|---|---|---|---|---|---|
| `pp.account.provider-changed` | Account | Account | Search (`pp-search-{vn,th}`), Booking (`pp-booking-{vn,th}`), Event Notification (`pp-event-main`), PMS Integration (`pp-pms-main`) | `providerId` | 3 | compact · giữ trạng thái cuối | `pp.account.provider-changed.dlt` | [[#ProviderChanged\|ProviderChanged]] · PP-SEARCH-S01/S02, PP-SEARCH-M01 🎁, PP-EVENT-U01 🎁, PP-MONEY-U01 🎁 |
| `pp.catalogue.branch-changed` | Catalogue | Catalogue | Search (`pp-search-{vn,th}`), Booking (`pp-booking-{vn,th}`), PMS Integration (`pp-pms-main`) | `branchId` | 3 | compact · giữ trạng thái cuối | `pp.catalogue.branch-changed.dlt` | [[#BranchChanged\|BranchChanged]] · PP-SEARCH-S01/U01, PP-BOOK-S01 |
| `pp.catalogue.listing-changed` | Catalogue | Catalogue | Search (`pp-search-{vn,th}`), Booking (`pp-booking-{vn,th}`), PMS Integration (`pp-pms-main`) | `roomId` | 3 | compact · giữ trạng thái cuối | `pp.catalogue.listing-changed.dlt` | [[#ListingChanged\|ListingChanged]] · PP-ROOM-S02/S04, PP-SEARCH-S03, PP-DISCOUNT-S02, PP-PMS-S02 |
| `pp.booking.inventory-changed` | Booking | Booking | Search (`pp-search-{vn,th}`), Catalogue (`pp-catalogue-{vn,th}`) | `roomId` | 3 | compact · giữ trạng thái cuối | `pp.booking.inventory-changed.dlt` | [[#InventoryChanged\|InventoryChanged]] · PP-SEARCH-S03, PP-ROOM-S04, SM-07 |
| `pp.booking.status-changed` | Booking | Booking | PMS Integration (`pp-pms-status`) | `bookingId` | 3 | delete · 7 ngày | `pp.booking.status-changed.dlt` | [[#BookingStatusChanged\|BookingStatusChanged]] · PP-BOOK-S02, PP-PMS-S01, SM-08/17 |
| `pp.rating.summary-updated` | Rating | Rating | Search (`pp-search-{vn,th}`) | `providerId` | 3 | compact · giữ trạng thái cuối | `pp.rating.summary-updated.dlt` | [[#RatingSummaryUpdated\|RatingSummaryUpdated]] · PP-RATING-S01, PP-SEARCH-S02, SM-12 |
| `pp.search.top-providers.request` | Search | Event Notification | Search (`pp-search-requests`) | `cityCode` | 3 | delete · 48 giờ | `pp.search.top-providers.request.dlt` | [[#TopProvidersRequest\|TopProvidersRequest]] · PP-EVENT-U01/U02 🎁, SM-13 |
| `pp.search.top-providers.response` | Event Notification | Search | Event Notification (`pp-event-responses`) | `cityCode` | 3 | delete · 48 giờ | `pp.search.top-providers.response.dlt` | [[#TopProvidersResponse\|TopProvidersResponse]] · PP-EVENT-U01/U02 🎁, SM-13 |
| `pp.pms.quote.request` | Booking | PMS Integration | Booking (`pp-booking-requests`) | `roomId` | 3 | delete · 48 giờ | `pp.pms.quote.request.dlt` | [[#PmsQuoteRequest\|PmsQuoteRequest]] · PP-PMS-S01, PP-BOOK-S01, SM-17 |
| `pp.pms.quote.response` | PMS Integration | Booking | PMS Integration (`pp-pms-responses`) | `roomId` | 3 | delete · 48 giờ | `pp.pms.quote.response.dlt` | [[#PmsQuoteResponse\|PmsQuoteResponse]] · PP-PMS-S01, PP-BOOK-S01, SM-17 |
| `pp.pms.booking-create.request` | Booking | PMS Integration | Booking (`pp-booking-requests`) | `pmsBookingId` | 3 | delete · 48 giờ | `pp.pms.booking-create.request.dlt` | [[#PmsBookingCreateRequest\|PmsBookingCreateRequest]] · PP-PMS-S01, PP-BOOK-S01/U01, SM-08/17 |
| `pp.pms.booking-create.response` | PMS Integration | Booking | PMS Integration (`pp-pms-responses`) | `pmsBookingId` | 3 | delete · 48 giờ | `pp.pms.booking-create.response.dlt` | [[#PmsBookingCreateResponse\|PmsBookingCreateResponse]] · PP-PMS-S01, PP-BOOK-S01/U01, SM-08/17 |
| `pp.pms.booking-cancel.request` | Booking | PMS Integration | Booking (`pp-booking-requests`) | `pmsBookingId` | 3 | delete · 48 giờ | `pp.pms.booking-cancel.request.dlt` | [[#PmsBookingCancelRequest\|PmsBookingCancelRequest]] · PP-PMS-S01, SM-08/17 |
| `pp.pms.booking-cancel.response` | PMS Integration | Booking | PMS Integration (`pp-pms-responses`) | `pmsBookingId` | 3 | delete · 48 giờ | `pp.pms.booking-cancel.response.dlt` | [[#PmsBookingCancelResponse\|PmsBookingCancelResponse]] · PP-PMS-S01, SM-08/17 |

Mọi topic dùng RF 1 theo thiết kế một broker. Mỗi `<topic>.dlt` do PP vận hành, có 1 partition, `cleanup.policy=delete`, retention đề xuất 7 ngày và dùng schema [[#DeadLetter|DeadLetter]]. Consumer của topic gốc có `Write/Describe` trên đúng DLT đó. Admin vận hành đọc DLT bằng group `pp-admin-dlt`. Giữ key gốc khi key hợp lệ theo catalog, còn record có key hỏng hoặc lộ dữ liệu dùng UUID mới sinh. 14 dòng trên ánh xạ 1:1 sang 14 DLT, kể cả topic phản hồi. DLT không có DLT con.

Topic compact giữ trạng thái cuối của mỗi key bằng `cleanup.policy=compact`, với retention thời gian đề xuất `retention.ms=-1`; các segment chưa compact có thể còn phiên bản cũ. Topic `delete` hết hạn theo segment, nên 48 giờ/7 ngày là cửa sổ thiết kế. Đo lag, lưu lượng, dung lượng log active/dirty, backlog và quarantine ở M2 GĐ2. Nếu backlog `delete` vượt cửa sổ cần đối soát từ DB nghiệp vụ và bản ghi outcome. Một broker giữ cấu hình đơn giản, còn lỗi ổ đĩa/broker có thể làm mất log.

`{vn,th}` mở rộng thành hai group độc lập. Mọi shard group nhận snapshot branch/listing/inventory. Shard có `countryCode` phù hợp upsert, shard khác gỡ projection cục bộ và giữ version marker để tránh tái hiện bản cũ. Provider và rating theo `providerId` phải tới mọi shard cần dùng, kể cả provider cư trú nước khác với branch. Global directory do applier của service cập nhật từ outbox shard, theo D05. `main` là DB đơn của Event/PMS cho projection. Các request dùng group chung theo service, route tới shard trong handler. Hai instance Booking cùng `pp-booking-requests`, session timeout đề xuất 10 s. Phản hồi quay về group service gửi, ghép theo correlation ghi bền vững.

## 2. Envelope và dữ liệu

Payload camelCase, DB snake_case, ID PP dạng UUID, ID PMS là định danh mờ dài tối đa 64 ký tự. Timestamp UTC, date địa phương, enum UPPER_SNAKE_CASE, tiền dạng `currency` và decimal string 2 chữ số `value`. Mỗi ví dụ bên dưới là **value JSON**. Kafka key là giá trị trường từ catalog, kể cả response lỗi có `payload: null`.

| Trường | Hợp đồng |
|---|---|
| `messageId`, `correlationId` | UUID. Mỗi lần gửi request/reply mới dùng `messageId` mới. Resend giữ `correlationId` và business key. Reply copy correlation và key gốc. Event dùng ID nghiệp vụ ổn định làm correlation. |
| `type`, `version`, `source`, `sentAt` | Type theo catalog, `version=1` là phiên bản schema, `source` là slug Account/Catalogue/Search/Booking/Rating/Event/PMS viết thường, `sentAt` lúc gửi attempt. Dùng Write ACL để ràng buộc producer theo topic. Consumer chỉ đối chiếu `source` với route đã biết, vì record Kafka không mang SASL principal đã xác thực. Mở rộng tương thích dùng trường tùy chọn. Đổi phá vỡ hợp đồng cần tăng version và kiểm hỗ trợ khi rollout. |
| `replyTo`, `attempt`, `deadlineAt` | Chỉ request. Reply topic phải khớp bảng route cố định, không cấp quyền dựa vào nội dung message. `attempt` bắt đầu từ 1. `deadlineAt` giới hạn tuyệt đối của attempt nội bộ, cũng phải nằm trong ngân sách còn lại của chặng ngoài. PMS Quote/Create/Cancel nội bộ tối đa 2 s. |
| `status`, `error`, `payload` | Reply có `status=OK` hoặc `ERROR`. Lỗi có `error.code/message/retryable`, `details` tùy chọn theo allowlist và `payload=null`. Request và event có `payload` object. Reply ghép lỗi hoặc thành công bằng correlation. |
| `aggregateId`, `sourceVersion`, `countryCode` | Event lưu aggregate ID và version trạng thái tăng đơn điệu theo key. Country của branch cho routing phòng/booking; country của provider chỉ mô tả cư trú. Rating tổng theo provider không có country. |

Allowlist payload theo mục 4–7. Mật khẩu/token, thông tin thanh toán thẻ, giấy tờ, thông tin đăng nhập và link ký tạm thời thuộc miền nguồn. Logo và ảnh chỉ dùng object key công khai tương ứng. Payee ưu tiên `PAYPAL_MERCHANT_ID`; nếu cần `PAYPAL_EMAIL`, dùng `payee.type=PAYPAL_EMAIL` và `payee.encryptedValue` với khóa dành riêng cho Booking, theo đề xuất chờ team duyệt. Search, Event và PMS Integration bỏ trường payee khi ghi projection. Việc cho phép `PAYPAL_EMAIL` dùng cơ chế bảo vệ đã kiểm chứng là điều kiện trước khi triển khai biến thể này. Dữ liệu nối biên CP/PMS được ánh xạ qua allowlist riêng của contract, gồm cả khi chạy mock.

## 3. Inventory và replay projection

Đề xuất chọn `roomId` làm key snapshot. `sourceVersion` tăng theo **phòng** trong cùng giao dịch ghi tồn kho và outbox. Payload gồm `windowStart` theo ngày branch và `windowEndExclusive`, tối đa 366 đêm, với tối đa một phần tử mỗi `stayDate`. Phần tử chỉ có mặt khi `heldQuantity` hoặc `confirmedQuantity` khác 0. Consumer thay nguyên tập đêm của phòng và coi ô vắng trong cửa sổ là 0, gỡ các đêm đã rời cửa sổ, giữ số liệu ngoài cửa sổ ở DB gốc. Khoảng tra ngoài cửa sổ không trả giả định còn phòng. `activeBookingCount` là toàn bộ booking active của phòng theo SM-05/07, gồm booking tồn tại ngoài cửa sổ nếu nguồn còn lưu. Khi listing ngừng hoạt động, Booking phát trạng thái `ARCHIVED` với danh sách rỗng sau khi xác nhận hết booking active. Search kết hợp trạng thái listing và nguồn tồn kho trước khi cho kết quả, đồng thời giữ phiên bản khi projection bị gỡ.

Bound này team PP duyệt 2026-11-30 (PQ-52). Test worst case dùng JSON canonical UTF-8 gọn, 366 phần tử, cả hai số lượng kiểu SMALLINT ở 32767, ID UUID và metadata hợp lệ, với biên hard validation **64 KiB** tính cả value và dự trù framing/header cho record. Dự tính 73 byte/phần tử kể cả dấu phẩy, thêm tối đa 1 KiB envelope và metadata, tổng dưới 28 KiB. Đề xuất broker/topic `max.message.bytes` tối thiểu 1 MiB (đồng bộ với `message.max.bytes`), producer `max.request.size` tối thiểu 1 MiB, consumer `max.partition.fetch.bytes` tối thiểu 1 MiB và `fetch.max.bytes` đủ cho các partition. Xác nhận cấu hình thật và batch overhead ở GĐ2. Thử giới hạn ở producer và consumer. Cửa sổ phải được FE/BE và Search/Quote kiểm nhất quán theo lịch branch, có job cập nhật mốc và outbox khi cửa sổ thay đổi. Nếu nhu cầu hợp lệ vượt 366 hoặc kích thước vượt ngưỡng, duyệt thiết kế `roomId + stayDate` cùng projection tổng hợp `activeBookingCount` riêng và cờ đêm đã bỏ trước khi triển khai. Giữ yêu cầu đặt phòng, tuyệt đối tránh cắt bớt payload hợp lệ.

Năm projection dùng full state và cờ kết thúc thay cho tombstone. Consumer so `sourceVersion` nguyên tử theo key, giữ version của state đã loại, park khi cha chưa đến, và chỉ cập nhật kho dẫn xuất sau khi commit DB. Consumer giữ offset tiến được qua record đã ghi park bền vững, sau đó áp dụng phiên bản hợp lệ mới nhất khi cha có mặt. Account khi chuyển shard tiếp tục tăng version qua lần switch. Relay serialize theo key, kiểm generation đang hoạt động và fence producer cũ bằng `transactional.id` ổn định theo topic/generation (các consumer đọc theo `read_committed`). Trước khi append, relay loại version thấp hơn snapshot đã phát hoặc dựng lại bản mới nhất từ DB với khóa theo key. Phiên bản cũ bị chặn **trước append**, vì compaction giữ theo offset. Bản ghi DLT của projection chỉ làm căn cứ dựng lại snapshot mới nhất từ nguồn qua relay đang có quyền. Bản sao đọc hỏng thì dựng staging trống hoặc chứng minh phủ hết tập key, replay đến watermark, rồi kiểm key/count/version và Redis/ES trước khi cắt chuyển. Rebuild chỉ ghi projection, còn PMS publication và các hiệu ứng ngoài được đối soát riêng trước khi bật lại. Khi broker mất hoặc DB nguồn rollback, cách đã duyệt (PQ-52) là snapshot sang generation mới và đối soát hiệu ứng ngoài theo walkthrough D06 §6.5. Riêng mất Máy 6, M2 không có quy trình dựng lại (D15 V11).

## 4. Projection và booking status


### ProviderChanged

Dùng cho tên, loại, logo và trang chi tiết của Search, tên/logo thông báo của Event và dữ liệu nhận tiền của Booking. PMS Integration giữ bản sao mọi provider để đăng phòng lên Shared PMS và không ghi `payee` (D18-7); group mới `pp-pms-main` đọc topic compact từ đầu. `countryCode` là nước cư trú, cả hai shard Search/Booking đều upsert theo `providerId`. `status` nhận `ACTIVE`, `DISABLED` hoặc `DELETED` cho projection. `DISABLED`/`DELETED` loại provider khỏi kết quả và chặn quote mới, đồng thời giữ phiên bản và lịch sử booking cần thiết. Với `DELETED`, các trường hiển thị và `payee` về `null`.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000101",
  "correlationId": "10000000-0000-4000-8000-000000000201",
  "type": "ProviderChanged",
  "version": 1,
  "source": "account",
  "sentAt": "2026-11-25T10:00:00Z",
  "countryCode": "VN",
  "aggregateId": "10000000-0000-4000-8000-000000000001",
  "sourceVersion": 9,
  "payload": {
    "providerId": "10000000-0000-4000-8000-000000000001",
    "status": "ACTIVE",
    "displayName": "Lotus Hotel",
    "providerCategory": "HOTEL",
    "logoObjectKey": "providers/lotus/logo.webp",
    "description": "City hotel",
    "publicWebsite": "https://lotus.example",
    "publicPhoneE164": null,
    "payee": {
      "type": "PAYPAL_MERCHANT_ID",
      "value": "EXAMPLE00001"
    }
  }
}
```

### BranchChanged

`countryCode` là nước của branch. `timeZone` dùng mã IANA để tính ngày địa phương. `status` nhận `ACTIVE` hoặc `ARCHIVED`. Archive giữ khóa và phiên bản, loại branch cùng các listing con khỏi kết quả mới. Booking giữ bản sao thông tin branch dùng cho tính ngày và kiểm khả dụng. `cityCode` theo dạng `VN-SGN`; `cityName` là tên city lấy từ Catalogue. PMS Integration giữ bản sao mọi branch (D18-7).

```json
{
  "messageId": "10000000-0000-4000-8000-000000000102",
  "correlationId": "10000000-0000-4000-8000-000000000202",
  "type": "BranchChanged",
  "version": 1,
  "source": "catalogue",
  "sentAt": "2026-11-25T10:00:00Z",
  "countryCode": "VN",
  "aggregateId": "10000000-0000-4000-8000-000000000002",
  "sourceVersion": 3,
  "payload": {
    "branchId": "10000000-0000-4000-8000-000000000002",
    "providerId": "10000000-0000-4000-8000-000000000001",
    "status": "ACTIVE",
    "name": "Lotus Central",
    "address": "10 Example Street",
    "cityCode": "VN-SGN",
    "cityName": "Ho Chi Minh City",
    "timeZone": "Asia/Ho_Chi_Minh"
  }
}
```

### ListingChanged

`discountPolicy` là gói Premium đang có hiệu lực (`null` khi gỡ). `imageObjectKeys` giữ thứ tự hiển thị, có tối đa 10 phần tử; rỗng khi phòng chưa tải ảnh, lúc đó Search không trả phòng cho khách và PMS Integration chưa đăng (R16). Khi `status=ARCHIVED`, Booking từ chối quote mới, Search loại listing và PMS Integration xử lý gỡ phòng nếu trước đó đã công bố. `sharedToPms` là lựa chọn chia sẻ, PMS Integration vẫn kiểm quyền gói theo PP-PMS-S02 trước khi gửi và giữ bản sao các phòng đã bật chia sẻ, có gói hay chưa (D18-7). Đường hợp nhất trạng thái phát/gỡ phòng tại SM-16.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000103",
  "correlationId": "10000000-0000-4000-8000-000000000203",
  "type": "ListingChanged",
  "version": 1,
  "source": "catalogue",
  "sentAt": "2026-11-25T10:00:00Z",
  "countryCode": "VN",
  "aggregateId": "10000000-0000-4000-8000-000000000003",
  "sourceVersion": 7,
  "payload": {
    "roomId": "10000000-0000-4000-8000-000000000003",
    "branchId": "10000000-0000-4000-8000-000000000002",
    "providerId": "10000000-0000-4000-8000-000000000001",
    "status": "ACTIVE",
    "name": "Deluxe Double",
    "description": null,
    "roomType": "DOUBLE_BED",
    "amenities": [
      "FREE_WIFI",
      "AIR_CONDITIONING"
    ],
    "maxGuests": 2,
    "quantity": 10,
    "pricePerNight": {
      "currency": "USD",
      "value": "45.00"
    },
    "discountPolicy": {
      "packageId": "10000000-0000-4000-8000-000000000006",
      "name": "Winter Premium",
      "percent": 10
    },
    "coverThumbnailKey": "rooms/lotus/cover-thumb.webp",
    "imageObjectKeys": [
      "rooms/lotus/cover.webp"
    ],
    "sharedToPms": true
  }
}
```

### InventoryChanged

Theo §3. Snapshot đầy đủ gồm các đêm có giữ hoặc xác nhận trong cửa sổ và số booking active toàn phòng. Mọi đêm còn lại trong cửa sổ có hai bộ đếm bằng 0.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000104",
  "correlationId": "10000000-0000-4000-8000-000000000204",
  "type": "InventoryChanged",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "countryCode": "VN",
  "aggregateId": "10000000-0000-4000-8000-000000000003",
  "sourceVersion": 11,
  "payload": {
    "roomId": "10000000-0000-4000-8000-000000000003",
    "status": "ACTIVE",
    "windowStart": "2026-11-25",
    "windowEndExclusive": "2027-11-26",
    "activeBookingCount": 2,
    "nights": [
      {
        "stayDate": "2026-12-24",
        "heldQuantity": 1,
        "confirmedQuantity": 1
      }
    ]
  }
}
```

### BookingStatusChanged

Chỉ phát cho booking nguồn PMS khi lễ tân duyệt/hủy hoặc có chuyển trạng thái cần báo PMS theo SM-08/17. `CONFIRMED` và `CANCELLED` là hai trạng thái thông báo. ID nghiệp vụ trong `correlationId` giữ nguyên khi relay gửi lại. PMS Integration xử lý idempotent và tách kết quả nghiệp vụ khỏi việc trả lời RPC. Audit/cơ chế gửi outcome tiếp được lưu trong DB, vì log này hết hạn sau 7 ngày. `cancelledBy` (`CUSTOMER`, `RECEPTIONIST` hoặc `null`) và `reason` (tối đa 500 ký tự hoặc `null`) lấy từ `reservation`. Khi gửi `pms.reservation.outcome`, PMS Integration đổi tên `decidedAt` thành `occurredAt` và dùng `correlationId` làm `outcomeId` (contract PP §5.4).

```json
{
  "messageId": "10000000-0000-4000-8000-000000000105",
  "correlationId": "10000000-0000-4000-8000-000000000205",
  "type": "BookingStatusChanged",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "countryCode": "VN",
  "aggregateId": "10000000-0000-4000-8000-000000000004",
  "sourceVersion": 2,
  "payload": {
    "bookingId": "10000000-0000-4000-8000-000000000004",
    "pmsBookingId": "PMS-S09-10023",
    "status": "CONFIRMED",
    "decidedAt": "2026-11-25T09:59:59Z",
    "cancelledBy": null,
    "reason": null
  }
}
```

### RatingSummaryUpdated

Bản đầy đủ tại thời điểm `asOf` do CP tính và Rating xác thực là mới hơn. Cả hai shard Search nhận theo `providerId`. `reviewCount=0` và `overallAverage=null` biểu thị chưa có review. Rating bị rút khỏi snapshot dùng `status=REMOVED` cùng 0 và `null`, Search gỡ số liệu nhưng giữ phiên bản.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000106",
  "correlationId": "10000000-0000-4000-8000-000000000206",
  "type": "RatingSummaryUpdated",
  "version": 1,
  "source": "rating",
  "sentAt": "2026-11-25T10:00:00Z",
  "aggregateId": "10000000-0000-4000-8000-000000000001",
  "sourceVersion": 12,
  "payload": {
    "providerId": "10000000-0000-4000-8000-000000000001",
    "status": "ACTIVE",
    "overallAverage": 4.7,
    "reviewCount": 18,
    "asOf": "2026-11-25T09:57:00Z"
  }
}
```

## 5. Request và response của Search

### TopProvidersRequest

Event gọi Search theo thành phố và khoảng ngày địa phương của sự kiện, giữ `correlationId` trong DB. Khoảng sự kiện mang cả ngày `endDate`, Search chuyển sang các đêm cần kiểm theo contract Event. Mốc chờ mỗi attempt là 10 s theo đề xuất. Nếu hết lượt chờ của attempt, SM-13 lên lịch lại tới hết `endDate`.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000107",
  "correlationId": "10000000-0000-4000-8000-000000000300",
  "type": "TopProvidersRequest",
  "version": 1,
  "source": "event",
  "sentAt": "2026-11-25T10:00:00Z",
  "replyTo": "pp.search.top-providers.response",
  "attempt": 1,
  "deadlineAt": "2026-11-25T10:00:10Z",
  "payload": {
    "cityCode": "VN-SGN",
    "startDate": "2026-12-24",
    "endDate": "2026-12-25"
  }
}
```

### TopProvidersResponse

Kết quả có 0 đến 2 provider có phòng còn trống cho ngày sự kiện. Sắp theo rating giảm dần, số review giảm dần, tên A–Z, cuối cùng `providerId` để ổn định thứ tự khi các tiêu chí bằng nhau. `pricePerNight` là giá thấp nhất của phòng đủ điều kiện trong city trước giảm giá. Event ánh xạ `logoObjectKey` thành URL công khai đúng contract `rs.event.notification`.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000108",
  "correlationId": "10000000-0000-4000-8000-000000000300",
  "type": "TopProvidersResponse",
  "version": 1,
  "source": "search",
  "sentAt": "2026-11-25T10:00:00Z",
  "status": "OK",
  "payload": {
    "cityCode": "VN-SGN",
    "providers": [
      {
        "providerId": "10000000-0000-4000-8000-000000000001",
        "providerName": "Lotus Hotel",
        "providerCategory": "HOTEL",
        "logoObjectKey": "providers/lotus/logo.webp",
        "pricePerNight": {
          "currency": "USD",
          "value": "45.00"
        },
        "overallRating": 4.7,
        "reviewCount": 18
      }
    ]
  }
}
```

## 6. Request và response PMS Integration ↔ Booking

Payload mục này sửa ngày 2026-11-30 theo [[sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/d18-pms-shared-design/02-pms-contract-provider-portals-draft|contract PMS phần PP (D18)]] và D18-7 → D18-9 (Tran Dinh Hai sửa, chờ Tran Nhat Minh review). Catalog chưa triển khai nên giữ `version` 1. Phần giao thức team PP duyệt 2026-11-30 (PQ-52). Ba cặp dưới đây là chặng nội bộ của PMS-API-12 (quote), PMS-API-13 (create) và PMS-API-14 (cancel) trong phần 3 PMS contract ([`pms-master` PR #11](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/11), commit `c8b51d9`).

### PmsQuoteRequest

Booking kiểm room, shard, ngày, số phòng, tồn kho và giá. `checkOut` là mốc loại trừ. PMS Integration đã kiểm quyền lợi gói trước khi yêu cầu. Request không mang số khách, vì request báo giá của đối tác không có và `booking_quote` không lưu; số khách đi cùng create.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000109",
  "correlationId": "10000000-0000-4000-8000-000000000301",
  "type": "PmsQuoteRequest",
  "version": 1,
  "source": "pms",
  "sentAt": "2026-11-25T10:00:00Z",
  "replyTo": "pp.pms.quote.response",
  "attempt": 1,
  "deadlineAt": "2026-11-25T10:00:02Z",
  "payload": {
    "roomId": "10000000-0000-4000-8000-000000000003",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-25",
    "quantity": 1
  }
}
```

### PmsQuoteResponse

Booking lưu báo giá ở `booking_quote` với `source = PMS_PARTNER` (D18-8) rồi trả đủ giá và hạn dùng, 15 phút sau khi tạo. PMS Integration thêm `discount: null` khi trả ra ngoài, vì PMS không chở Premium (PM6). Báo giá chưa giữ phòng.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000110",
  "correlationId": "10000000-0000-4000-8000-000000000301",
  "type": "PmsQuoteResponse",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "status": "OK",
  "payload": {
    "quoteId": "10000000-0000-4000-8000-000000000005",
    "roomId": "10000000-0000-4000-8000-000000000003",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-25",
    "nights": 1,
    "quantity": 1,
    "pricePerNight": {
      "currency": "USD",
      "value": "45.00"
    },
    "subtotal": {
      "currency": "USD",
      "value": "45.00"
    },
    "total": {
      "currency": "USD",
      "value": "45.00"
    },
    "expiresAt": "2026-11-25T10:15:00Z"
  }
}
```

### PmsBookingCreateRequest

`pmsBookingId` định danh duy nhất booking đã được PMS chuyển vào phạm vi PP. Booking lấy báo giá đã lưu của `quoteId` (D18-8) và dùng giá đó. `roomId`, ngày và `quantity` phải khớp báo giá; `quantity` không quá `adults + children`; `payment.mode` là `PARTNER_COLLECTED`, `status` là `CAPTURED`, `amount` bằng `total` của báo giá. Báo giá đã hết hạn vẫn được nhận khi `payment.capturedAt` không muộn hơn `expiresAt`. Booking kiểm lại tồn kho trong giao dịch giữ phòng, ghi `reservation.quote_id` (một báo giá chỉ dùng một lần), `captured_at` và thông tin khách vào `reservation_guest`. Mã squad đối tác ở lại PMS Integration (`pms_forwarded_booking.partner_squad_code`), vì Booking không lưu. Message chở thông tin cá nhân của khách, chỉ gồm bốn trường PM7: topic giữ 48 giờ, log không ghi trường khách, DLT chỉ giữ metadata theo §7.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000111",
  "correlationId": "10000000-0000-4000-8000-000000000302",
  "type": "PmsBookingCreateRequest",
  "version": 1,
  "source": "pms",
  "sentAt": "2026-11-25T10:00:00Z",
  "replyTo": "pp.pms.booking-create.response",
  "attempt": 1,
  "deadlineAt": "2026-11-25T10:00:02Z",
  "payload": {
    "pmsBookingId": "PMS-S09-10023",
    "quoteId": "10000000-0000-4000-8000-000000000005",
    "roomId": "10000000-0000-4000-8000-000000000003",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-25",
    "quantity": 1,
    "adults": 2,
    "children": 0,
    "guest": {
      "fullName": "Example Guest",
      "email": "guest@example.com",
      "phone": "+84901234567",
      "countryCode": "VN"
    },
    "payment": {
      "mode": "PARTNER_COLLECTED",
      "status": "CAPTURED",
      "amount": {
        "currency": "USD",
        "value": "45.00"
      },
      "capturedAt": "2026-11-25T09:59:40Z"
    }
  }
}
```

### PmsBookingCreateResponse

Business key `(PMS, CREATE, pmsBookingId)`. Thành công đã ghi booking và giữ tồn kho, trả ID dùng để định tuyến khi hủy, cùng các trường mà contract PP §5.2 cần. Trạng thái downstream bắt đầu `PENDING_APPROVAL`. Phần `orderId`, `squadCode`, tên provider, branch và phòng do Booking Relay trên Shared PMS tự thêm.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000112",
  "correlationId": "10000000-0000-4000-8000-000000000302",
  "type": "PmsBookingCreateResponse",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "status": "OK",
  "payload": {
    "pmsBookingId": "PMS-S09-10023",
    "bookingId": "10000000-0000-4000-8000-000000000004",
    "status": "PENDING_APPROVAL",
    "roomId": "10000000-0000-4000-8000-000000000003",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-25",
    "quantity": 1,
    "adults": 2,
    "children": 0,
    "total": {
      "currency": "USD",
      "value": "45.00"
    },
    "cancelledBy": null,
    "cancellationReason": null,
    "createdAt": "2026-11-25T10:00:00Z",
    "updatedAt": "2026-11-25T10:00:00Z"
  }
}
```

### PmsBookingCancelRequest

Business key `(PMS, CANCEL, pmsBookingId)`. Booking tra `bookingId` rồi kiểm nó thuộc đúng `pmsBookingId` và nguồn PMS, sau đó hủy theo SM-08 T8, T9 và ghi `cancelledBy`, `reason`. Booking đang `PENDING_APPROVAL` hoặc `CONFIRMED` hủy được khi hôm nay theo giờ branch chưa qua `checkOut`; sau đó trả `BOOKING_ENDED` (D18-9). Booking đã `CANCELLED` thì trả booking đã lưu (SM-08 T5). Squad đã thu tiền tự hoàn (PQ-13). Khi chưa có `bookingId`, PMS Integration xử lý theo SM-17 T6b, T8, T8b và đối soát PQ-55.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000113",
  "correlationId": "10000000-0000-4000-8000-000000000303",
  "type": "PmsBookingCancelRequest",
  "version": 1,
  "source": "pms",
  "sentAt": "2026-11-25T10:00:00Z",
  "replyTo": "pp.pms.booking-cancel.response",
  "attempt": 1,
  "deadlineAt": "2026-11-25T10:00:02Z",
  "payload": {
    "pmsBookingId": "PMS-S09-10023",
    "bookingId": "10000000-0000-4000-8000-000000000004",
    "cancelledBy": "CUSTOMER",
    "reason": "Change of plans"
  }
}
```

### PmsBookingCancelResponse

Kết quả thành công mang cùng các trường với create response, `status` là `CANCELLED`, và nhả hold theo SM-08. Booking lưu kết quả terminal để reply lặp mà chỉ áp dụng hiệu ứng một lần.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000114",
  "correlationId": "10000000-0000-4000-8000-000000000303",
  "type": "PmsBookingCancelResponse",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "status": "OK",
  "payload": {
    "pmsBookingId": "PMS-S09-10023",
    "bookingId": "10000000-0000-4000-8000-000000000004",
    "status": "CANCELLED",
    "roomId": "10000000-0000-4000-8000-000000000003",
    "checkIn": "2026-12-24",
    "checkOut": "2026-12-25",
    "quantity": 1,
    "adults": 2,
    "children": 0,
    "total": {
      "currency": "USD",
      "value": "45.00"
    },
    "cancelledBy": "CUSTOMER",
    "cancellationReason": "Change of plans",
    "createdAt": "2026-11-25T10:00:00Z",
    "updatedAt": "2026-11-25T10:00:00Z"
  }
}
```

### Reply lỗi

Mọi response trong catalog dùng chung biến thể `ERROR`. Ví dụ message nằm trên `pp.pms.booking-create.response`, key `PMS-S09-10023`. `correlationId` cũng là request ID trong log và ở bộ chuyển đổi lỗi ra biên.

Mã lỗi của ba cặp `pp.pms.*` theo contract PP §5. `BOOKING_UNAVAILABLE` và `BOOKING_IN_PROGRESS` có `retryable` true; các mã còn lại false.

| Cặp | Booking trả trên `pp.pms.*.response` | PMS Integration tự trả ra ngoài, không cần Booking |
|---|---|---|
| Quote | `ROOM_NOT_FOUND`, `INVALID_DATE_RANGE`, `INVALID_QUANTITY`, `NOT_ENOUGH_ROOMS`, `BOOKING_UNAVAILABLE` | `LISTING_NOT_PUBLISHED`, `SUBSCRIPTION_INACTIVE` |
| Create | `QUOTE_NOT_FOUND`, `QUOTE_EXPIRED`, `QUOTE_MISMATCH`, `QUANTITY_EXCEEDS_GUESTS`, `PAYMENT_NOT_COMPLETED`, `PAYMENT_AMOUNT_MISMATCH`, `NOT_ENOUGH_ROOMS`, `BOOKING_UNAVAILABLE` | `LISTING_NOT_PUBLISHED`, `SUBSCRIPTION_INACTIVE` (SM-17 T1b), `BOOKING_NOT_FOUND` (SM-17 T1c), lời từ chối đã lưu khi PMS gửi lại (SM-17 T1d) |
| Cancel | `BOOKING_ENDED`, `BOOKING_NOT_FOUND`, `BOOKING_UNAVAILABLE` | `BOOKING_IN_PROGRESS` (SM-17 T6b), `BOOKING_NOT_FOUND` (SM-17 T8, T8b) |

**Cờ `keyClosed` (D18-20).** Booking không gửi cờ trên `pp.pms.*.response`. PMS Integration thêm `error.details.keyClosed` = `true` khi trả ra `pms.reservation.create.response` mọi lời từ chối create (lỗi của Booking qua SM-17 T2b, lỗi tự trả qua T1b, T1c, T1d), và khi trả `BOOKING_NOT_FOUND` trên `pms.reservation.cancel.response` (T8, T8b), luôn sau khi đã commit dòng của khóa. Lỗi `retryable` true (`BOOKING_UNAVAILABLE`, `BOOKING_IN_PROGRESS`) không có cờ. Phần 3 PMS contract (§3, §8, §9, §13) coi `BOOKING_NOT_FOUND` không cờ, và lời từ chối một lần gửi lại không cờ, là chưa phải kết quả cuối: thiếu cờ thì PMS đối soát tiếp và khách chưa được hoàn tiền. Sửa ngày 2026-12-01 (Tran Dinh Hai, chờ Tran Nhat Minh review).

```json
{
  "messageId": "10000000-0000-4000-8000-000000000115",
  "correlationId": "10000000-0000-4000-8000-000000000302",
  "type": "PmsBookingCreateResponse",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "status": "ERROR",
  "error": {
    "code": "BOOKING_UNAVAILABLE",
    "message": "Booking is temporarily unavailable.",
    "retryable": true
  },
  "payload": null
}
```

## 7. Dead letter và phát lại

### DeadLetter

Payload dùng chung cho **tất cả** DLT nêu trong §1. Ví dụ từ `pp.pms.booking-create.request` đưa vào `pp.pms.booking-create.request.dlt`, key `PMS-S09-10023`. DLT chỉ giữ vị trí record, mã lỗi ổn định, group, số lần xử lý, thời điểm và ID mờ của record trong quarantine mã hóa. `quarantineRef` có thể `null` nếu record bị từ chối lưu theo phân loại dữ liệu. Quarantine tách quyền đọc khỏi quyền đọc DLT, đặt TTL đề xuất 7 ngày và ghi audit truy cập. Loại credential và các trường cấm khỏi dữ liệu lưu giữ. Envelope DLT dùng correlation gốc khi xác thực được UUID, nếu không thì sinh ID vụ việc. Admin chỉ re-drive sau khi xác nhận còn hợp lệ, còn ngân sách thời gian và có quyền thao tác, qua đường publish của service nguồn có kiểm phiên bản và idempotency. Request đã quá hạn chỉ được đối soát từ kết quả bền vững hoặc khởi tạo lượt hợp lệ theo chính sách nguồn và business key gốc. ACK từ broker cho bản ghi DLT là điều kiện commit offset gốc, rồi mới ghi nhận xử lý xong. Tín hiệu và quy trình vận hành được mô tả tại walkthrough.

```json
{
  "messageId": "10000000-0000-4000-8000-000000000116",
  "correlationId": "10000000-0000-4000-8000-000000000216",
  "type": "DeadLetter",
  "version": 1,
  "source": "booking",
  "sentAt": "2026-11-25T10:00:00Z",
  "payload": {
    "originalTopic": "pp.pms.booking-create.request",
    "originalPartition": 0,
    "originalOffset": 726,
    "consumerGroup": "pp-booking-requests",
    "failureCode": "INVALID_PAYLOAD",
    "processingAttempts": 1,
    "quarantineRef": "10000000-0000-4000-8000-000000000700",
    "failedAt": "2026-11-25T10:00:00Z"
  }
}
```

## 🔗 Liên kết kiến thức

- [[sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/d03-service-decomposition/01-service-decomposition-walkthrough|D03 Service Decomposition]]
- [[sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/d05-data-storage-strategy/01-data-storage-strategy-walkthrough|D05 Data Storage Strategy]]
- [[sandbox/handoffs/handoffs-milestone-1/ho-m1-03-d04-data-model-erd-conventions/04-state-machines|State Machines SM-07/08/12/13/16/17/18]]
- [[design-rationales/integration-design-rationales/02-pms-shared-design-rationale|Rationale PMS]]
- [[design-rationales/integration-design-rationales/03-messaging-integration-rationale|Rationale D06]]
- [[assignment-requirements/forum-qna/discussion-02/03-interpretation|Forum D02]]
- [[assignment-requirements/clarifications/01-2026-11-24-bonus-feature-announcement|CL-01]]
