# Phản hồi của Squad 4 (Provider Portal) cho questionnaire PMS

Tài liệu này giới thiệu PP Squad 4 và trả lời 20 câu trong `02-squad-4-pms-questionnaire.md`. Nó dùng để đối chiếu và thống nhất contract, không phải thỏa thuận đã ký. Technical terms, identifiers và tên field giữ nguyên bằng English.

## 1. Phạm vi tham gia và trạng thái tài liệu

**Phạm vi.** Chỉ Provider Portal của Squad 4 tham gia PMS, để khách của Squad 9 và Squad 10 tìm và đặt được phòng do PP Squad 4 quản lý. Phạm vi này đã được giảng viên xác nhận.

**Cách phân loại thông tin trong tài liệu.**

| Nhãn                 | Ý nghĩa                                                                                                            |
| -------------------- | ------------------------------------------------------------------------------------------------------------------ |
| Đã có trong thiết kế | Có tài liệu hoặc schema cụ thể của Squad 4. Chưa chứng minh là đã có code. |
| Có implementation    | Đã thấy code hoặc cấu hình tương ứng.                                 |
| Chưa đủ bằng chứng   | "Chưa đủ bằng chứng để xác nhận từ các nguồn đã kiểm tra."                                                         |
| Cần thống nhất       | Lựa chọn contract hoặc nghiệp vụ chưa được các bên chốt.                                                           |

Nội dung dưới nhãn "Contract hiện tại" trong questionnaire là đề xuất của Squad 9 (Squad 10 mới đồng ý một phần). Squad 4 coi đó là bản nháp, không phải thỏa thuận đã được Squad 4 chấp nhận. Schema giống nhau ở hai bên cũng không có nghĩa Squad 4 đã đồng ý toàn bộ contract.

## 2. Tổng quan PP Squad 4

**Phạm vi accommodation và dữ liệu địa lý.**

- **Quốc gia:** 2 nước, Pháp (`FR`) và Đức (`DE`).
- **Provider:** mỗi provider chọn một loại chỗ ở (`providerCategory`) ở profile của mình: `RESORT`, `HOTEL`, `MOTEL_HOSTEL` hoặc `HOMESTAY`.
- **Branch:** một provider có một hoặc nhiều branch. Mỗi branch là một cơ sở lưu trú, nằm trong một thành phố (`cityCode`) và có múi giờ IANA riêng (`timezone`).
- **Room:** mỗi branch có các loại phòng, xem Câu 5.

**Cách trao đổi với PMS.** PP Squad 4 trao đổi message với PMS chỉ qua các topic `pms.*` đã thống nhất.

**Room và inventory model.** Một "room" trong PP là một loại phòng của một branch. Số phòng còn trống không được lưu sẵn: `booking-service` tính theo từng đêm. Provider chọn chia sẻ từng phòng, và chỉ được chia sẻ khi có gói PMS còn hiệu lực.

**Quote và booking lifecycle**. Quote có hiệu lực 15 phút và không giữ phòng; phòng chỉ được giữ khi tạo booking. Booking mới ở PENDING và không tự hết hạn, lễ tân duyệt hoặc từ chối. Trạng thái: `PENDING`, `APPROVED`, `CHECKED_IN`, `NO_SHOW`, `CANCELLED`, `REJECTED`.

**Payment model hiện tại.** Toàn bộ tiền là USD, số nguyên cent. CP thu tiền trước, PP xác minh, giữ tiền, rồi chuyển cho provider khi duyệt hoặc hoàn lại khi từ chối. Hoàn tiền luôn là toàn phần. Không có mô hình "squad của khách thu tiền, trả lại sau" (xem Câu 11).

**Ảnh + rating.**

- Ảnh: PP phục vụ ảnh qua địa chỉ công khai `https://pp.roomscanner.dev/media/{imageId}`, không cần đăng nhập, trả 302 tới object công khai.
- Rating: PP không lưu và không tính điểm đánh giá. Khi cần, PP hỏi CP của Squad 4 qua interface CP–PP hiện có (`GetRatingStats`, `GetProviderRatings`).

**Sơ đồ.** Nét liền là đường kết nối hiện có. Nét đứt là đường đang đề xuất trong draft của Squad 9/10, chưa được Squad 4 chấp nhận. CP Squad 4 nằm ngoài PMS. Về vận chuyển, mọi đường đều đi qua Kafka; sơ đồ vẽ theo hướng nghiệp vụ.

```mermaid
flowchart LR
  subgraph SQ4["Squad 4"]
    CP4["Customer Portal Squad 4<br/>(không tham gia PMS)"]
    PP4["Provider Portal Squad 4"]
    K4[("Kafka Squad 4<br/>dùng chung PP và CP")]
  end
  subgraph PMS["PMS (draft Squad 9 và Squad 10)"]
    LP["Listing Publication<br/>(PP Squad 10)"]
    LS["Listing Search<br/>(CP Squad 9)"]
    BR["Booking Relay<br/>(PP Squad 9)"]
    RS["Rating Sharing<br/>(CP Squad 10)"]
  end
  CP4 <-->|"hiện có: roomscanner.cp.* / roomscanner.pp.*"| K4
  PP4 <-->|"hiện có"| K4
  PP4 -.->|"đề xuất: publish / withdraw listing"| LP
  BR -.->|"đề xuất: quote, create, cancel<br/>và outcome ngược lại"| PP4
  RS -.->|"đề xuất: rating snapshot (chưa chốt)"| PP4
  LS -.->|"không gọi PP Squad 4 trực tiếp<br/>(tìm trên bản sao của PMS)"| LP
```

## 3. Trả lời questionnaire

### A. Hệ thống và kết nối

### Câu 1. Tin Kafka của bạn trông như thế nào? Xin gửi một tin mẫu.

**Trả lời của Squad 4:** Câu trả lời dưới đây dựa trên contract hiện tại giữa PP và CP của Squad 4. Contract riêng cho PMS chưa được viết. Interface Kafka hiện có dùng JSON như sau.

- Request: `{ correlationId, operation, data }`.
- Reply OK: `{ correlationId, operation, status: "OK", data }`.
- Reply lỗi: `{ correlationId, operation, status: "ERROR", error }`.
- Trường vắng mặt được bỏ đi, không gửi `null`. Kết quả nghiệp vụ nằm trong `data.outcome`; `status: ERROR` chỉ dành cho lỗi validation và lỗi kỹ thuật.
- Metadata nằm ở **Kafka record headers**, không nằm trong JSON: `messageId`, `correlationId`, `eventType`, `schemaVersion`, `producedAt`.
- Event một chiều (ví dụ `BookingOutcomeChanged`) có body `{ eventType, occurredAt, data }`; `messageId` là id của dòng outbox và giữ nguyên khi gửi lại.
- Reply topic cố định theo contract, tin không mang `replyTo`. Không có `attempt`, `source`, `squadCode` trong envelope.
- Quy ước: tên field camelCase, giá trị liệt kê UPPER_SNAKE_CASE, ngày `YYYY-MM-DD` theo múi giờ branch, timestamp ISO-8601 UTC, tiền là số nguyên cent.

Ví dụ (dữ liệu giả; đây là ví dụ về envelope hiện có, không phải thỏa thuận cho PMS):

Request `CreateBooking`. Headers: `messageId: 0b7e6f4e-5d1c-4b6a-9a77-1f2e3d4c5b6a`, `correlationId: book-101`, `eventType: CreateBooking`, `schemaVersion: 1`, `producedAt: 2027-11-20T10:00:00Z`.

```json
{
  "correlationId": "book-101",
  "operation": "CreateBooking",
  "data": {
    "cpOrderId": "o-55a1",
    "quoteId": "s1_50b890e1432247a79ec1794f801d732b",
    "providerId": "b8b35016-3be9-4303-9165-30440cb6ade1",
    "customerId": "a2",
    "customerName": "Andy Nguyen",
    "paymentIntentId": "pi_3QabcXYZ"
  }
}
```

Reply OK (đặt phòng được chấp nhận, trạng thái `PENDING`):

```json
{
  "correlationId": "book-101",
  "operation": "CreateBooking",
  "status": "OK",
  "data": {
    "outcome": "ACCEPTED",
    "booking": {
      "cpOrderId": "o-55a1",
      "bookingId": "s1_5194270a06f24c198a59b43f14163011",
      "providerId": "b8b35016-3be9-4303-9165-30440cb6ade1",
      "branchId": "92e4a7da-815a-454f-9e4e-7fefa51aff04",
      "customerId": "a2",
      "location": { "countryCode": "FR", "cityCode": "LYS" },
      "timezone": "Europe/Paris",
      "checkInTime": "14:00",
      "checkIn": "2027-12-09",
      "checkOut": "2027-12-11",
      "bookingStatus": "PENDING",
      "version": 1,
      "totalAmount": { "amountCents": 16200, "currency": "USD" }
    }
  }
}
```

Reply lỗi (ví dụ minh họa; mã lỗi theo contract, nội dung `message` là ví dụ):

```json
{
  "correlationId": "book-103",
  "operation": "CreateBooking",
  "status": "ERROR",
  "error": {
    "code": "TEMPORARILY_UNAVAILABLE",
    "message": "Booking shard not reachable, resend with the same correlationId"
  }
}
```

Event một chiều `BookingOutcomeChanged` trên `roomscanner.pp.booking.event` (headers: `messageId` = id dòng outbox, `eventType`, `schemaVersion`, `producedAt`, `correlationId` là trace id):

```json
{
  "eventType": "BookingOutcomeChanged",
  "occurredAt": "2027-11-21T09:00:00Z",
  "data": {
    "cpOrderId": "o-55a1",
    "bookingId": "s1_5194270a06f24c198a59b43f14163011",
    "providerId": "b8b35016-3be9-4303-9165-30440cb6ade1",
    "branchId": "92e4a7da-815a-454f-9e4e-7fefa51aff04",
    "customerId": "a2",
    "location": { "countryCode": "FR", "cityCode": "LYS" },
    "timezone": "Europe/Paris",
    "checkInTime": "14:00",
    "checkIn": "2027-12-09",
    "checkOut": "2027-12-11",
    "bookingStatus": "APPROVED",
    "version": 3,
    "totalAmount": { "amountCents": 16200, "currency": "USD" }
  }
}
```

**Đối chiếu với draft:**

| Nội dung                                    | Draft (Squad 9/10)        | Squad 4                                                                                                                                                    |
| ------------------------------------------- | ------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Chỗ để metadata                             | Trong body JSON           | Trong Kafka headers                                                                                                                                        |
| Phần dữ liệu                                | `payload`                 | `data`                                                                                                                                                     |
| Loại tin                                    | `type`                    | `operation` (request/reply) hoặc `eventType` (event)                                                                                                       |
| Phiên bản                                   | `version`                 | header `schemaVersion`                                                                                                                                     |
| Thời điểm gửi                               | `sentAt`                  | header `producedAt`                                                                                                                                        |
| `source`, `squadCode`, `replyTo`, `attempt` | Có                        | Không có tương đương (reply topic cố định theo contract)                                                                                                   |
| `correlationId`                             | UUID                      | Chuỗi ≤128 ký tự, không bắt buộc UUID (ví dụ `book-101`)                                                                                                   |
| `messageId`                                 | Mới ở mỗi lần gửi         | Request/reply: mới ở mỗi lần gửi (khớp draft). Event outbox: giữ nguyên khi gửi lại (khác draft)                                                           |
| Lỗi                                         | Có `retryable`, `details` | `{ code, message, fieldErrors }`, không có `retryable`; gửi lại được hay không suy ra từ `code` (`TEMPORARILY_UNAVAILABLE`, `INTERNAL_ERROR` là retryable) |

**Đề nghị / Cần thống nhất:** Nếu hai squad giữ envelope của draft, cần một lớp adapter ánh xạ giữa hai envelope; chưa quyết định ai viết và đặt ở đâu (xem mục 5, điểm 7). Ví dụ dưới đây là **đề xuất mapping**, chưa phải contract: một `ReservationOutcome` từ PP Squad 4 theo envelope của draft. Giả định `squadCode` là mã squad gửi; draft ghi "nghĩa tùy loại tin" nên cần xác nhận.

```json
{
  "messageId": "7d2c9a10-3e4f-4b8a-9c1d-5e6f7a8b9c0d",
  "correlationId": "c3f1b2a4-0a7e-4d56-8b1e-2f6a9d0c4e11",
  "type": "ReservationOutcome",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-4",
  "sentAt": "2027-11-21T09:00:01Z",
  "payload": {
    "outcomeId": "7d2c9a10-3e4f-4b8a-9c1d-5e6f7a8b9c0d",
    "pmsBookingId": "pms-bk-0001",
    "bookingId": "s1_5194270a06f24c198a59b43f14163011",
    "status": "CONFIRMED",
    "occurredAt": "2027-11-21T09:00:00Z"
  }
}
```

Trong ví dụ này `outcomeId` lấy từ id dòng outbox, `pmsBookingId` ánh xạ từ `cpOrderId` (chưa thống nhất, xem Câu 15), `status: CONFIRMED` ánh xạ từ `APPROVED` (xem mục 4).

### Câu 2. Broker của bạn chạy ở đâu, bên ngoài kết nối và đăng nhập bằng cách nào?

**Trả lời của Squad 4:** Squad 4 có một broker Kafka duy nhất, dùng chung cho PP và CP. Đăng nhập bằng SASL/PLAIN, không TLS, mỗi team một user. Hiện chưa có phân quyền theo topic (ACL), chưa có TLS, chưa có tài khoản SCRAM và chưa giới hạn theo địa chỉ nguồn. Broker có thêm một cổng ngoài, nhưng chỉ để dev nối bằng tunnel, không dành cho đối tác.

**Đối chiếu với draft:** Mỗi squad một broker là phù hợp với Squad 4. Draft nêu SASL/SCRAM qua TLS, tài khoản chỉ dùng topic `pms.*` và giới hạn theo địa chỉ máy PMS; ba điều này broker Squad 4 hiện chưa có. Vì broker dùng chung với CP, tài khoản PMS cần ACL để không đọc được topic của CP.

**Đề nghị / Cần thống nhất:** Cách PMS nối vào broker Squad 4 (mạng, TLS, cơ chế SASL) chưa được quyết định. Squad 4 cần biết dải địa chỉ của máy PMS trước khi bàn mở cổng.

### B. Thông tin phòng

### Câu 3. Bạn có những thành phố nào ở Pháp và Đức?

**Trả lời của Squad 4:** 193 thành phố: 116 ở Pháp (`FR`, múi giờ `Europe/Paris`) và 77 ở Đức (`DE`, múi giờ `Europe/Berlin`). Mỗi mục gồm `countryCode`, `cityCode`, `name`, `timezone`.

```json
{
  "countryCode": "FR",
  "cityCode": "PAR",
  "name": "Paris",
  "timezone": "Europe/Paris"
}
```

**Đối chiếu với draft:** Khác ở định dạng. `cityCode` của Squad 4 gồm 3 chữ cái và đứng riêng với `countryCode`, không có tiền tố nước (`PAR`, không phải `FR-PAR`); tên field múi giờ là `timezone` (draft: `timeZone`). 193 mã là duy nhất trên cả hai nước.

**Đề nghị / Cần thống nhất:** Nếu draft giữ mẫu `XX-XXX`, Squad 4 sẽ viết một hàm chuyển đổi: ghép `countryCode` + `-` + `cityCode` (ví dụ `FR-PAR`) khi gửi ra ngoài và tách ra khi nhận vào. Squad 4 không đổi định dạng mã trong hệ thống của mình.

### Câu 4. Bạn có những loại phòng, loại chỗ ở và tiện ích nào?

**Trả lời của Squad 4:** Danh sách khớp với draft

- `roomType`: `BUNK_BED`, `SINGLE_TWIN_BED`, `DOUBLE_BED`
- `providerCategory`: `RESORT`, `HOTEL`, `MOTEL_HOSTEL`, `HOMESTAY`
- `amenities`:
  - `FREE_WIFI`, `PRIVATE_BATHROOM`, `AIR_CONDITIONING`
  - `DISABLED_FACILITIES`, `KITCHEN`, `WASHING_MACHINE`, `PETS_ALLOWED`

**Đối chiếu với draft:** Khớp về giá trị. Tên field của Squad 4 là `providerCategory` (draft: "loại chỗ ở") và `maxOccupancy` (số khách tối đa một phòng; draft: `maxGuests`).

### Câu 5. Mỗi khách sạn và phòng của bạn lưu những thông tin, ảnh và ID gì?

**Trả lời của Squad 4:** Squad 4 lưu dữ liệu theo ba mức: provider, branch và room (một loại phòng của một branch). Mỗi mức có ID dạng UUID riêng.

| Mức      | ID           | Thông tin lưu                                                                                      |
| -------- | ------------ | -------------------------------------------------------------------------------------------------- |
| Provider | `providerId` | `providerName`, `providerCategory`, `logoUrl`, `description` (có thể trống)                        |
| Branch   | `branchId`   | `address`, `countryCode`, `cityCode` (mỗi branch thuộc một thành phố). Data model có tên branch (`name`, ≤200 ký tự) nhưng contract hiện chưa gửi |
| Room     | `roomId`     | `roomName`, `roomType`, `description`, `maxOccupancy`, `amenities`, `images`, `pricePerNight`      |

- **Giá:** `pricePerNight` là số nguyên cent, USD, là giá gốc, chưa giảm giá.
- **Số phòng:** mỗi room có tổng số phòng thực tế (`total_quantity`, chỉ dùng nội bộ). Số phòng còn trống không được lưu mà tính theo từng đêm, nên contract hiện chỉ trả `availableQuantity`.
- **Ảnh:** logo và ảnh phòng đều là URL dạng `/media/{imageId}`. Mỗi phòng tối đa 10 ảnh, theo thứ tự.

**So với các trường trong draft:**

| Trường draft                             | PP Squad 4 hiện có                               | Ghi chú                                                                                     |
| ---------------------------------------- | ------------------------------------------------ | ------------------------------------------------------------------------------------------- |
| `roomId`                                 | `roomId`                                         | Khớp                                                                                        |
| `listingVersion`                         | Chưa có, Squad 4 sẽ bổ sung                      | Hiện có `version` riêng cho phòng và hồ sơ provider. Squad 4 sẽ thêm một số phiên bản gộp cho room, branch, profile và gói PMS |
| `provider.providerId`, tên, loại         | `providerId`, `providerName`, `providerCategory` | Khớp                                                                                        |
| `provider.logoUrl`                       | `logoUrl`                                        | Khớp về ý nghĩa                                                                             |
| `provider.description`                   | `description` (có thể trống)                     | Chưa có giới hạn 2.000 ký tự                                                                |
| `provider.website`                       | Không có                                         | Squad 4 sẽ không thêm `website`, vì phải thêm một field mới vào hồ sơ provider; PMS nên để field này tùy chọn |
| điện thoại công khai                     | Chưa có, Squad 4 sẽ bổ sung                      | Squad 4 sẽ gửi số điện thoại trong hồ sơ provider. Email của provider vẫn không công khai   |
| `branch.branchId`, địa chỉ, thành phố    | `branchId`, `address`, `countryCode`, `cityCode` | Data model có tên branch, contract chưa gửi; sẽ bổ sung nếu cần                             |
| `name`, `roomType`, `description`        | `roomName`, `roomType`, `description`            | Khớp                                                                                        |
| `maxGuests`                              | `maxOccupancy`                                   | Khác tên                                                                                    |
| `amenities`                              | `amenities`                                      | Khớp                                                                                        |
| `imageUrls` (1–10, ảnh đầu là bìa)       | `images` (URL theo thứ tự)                       | Tối đa 10 ảnh; chưa có quy tắc "ảnh đầu là ảnh bìa" và "ít nhất 1 ảnh"                      |
| `basePricePerNight`                      | `pricePerNight`                                  | Giá gốc, chưa giảm giá                                                                      |
| `totalRooms`                             | `total_quantity`                                 | Hiện chưa gửi ra ngoài, chỉ gửi `availableQuantity`                                         |
| `subscriptionValidTo`                    | `period_end` (có trong data model)               | Ngày hết hạn của gói PMS. Đã có trong data model, chưa có trong contract với đối tác. Cần thống nhất đó là ngày cuối còn hiệu lực hay ngày hết hạn |

*Bảng trên chỉ so sánh các field. Hiện chưa có contract PMS, nên các field có thể điều chỉnh cho phù hợp.*

**Publish và withdraw:** Một phòng chỉ được chia sẻ khi provider có gói PMS đang `ACTIVE` và phòng được bật chia sẻ (`share_to_pms = true`). Các lý do gỡ phòng trong draft (`PROVIDER_UNSHARED`, `ROOM_ARCHIVED`, `SUBSCRIPTION_ENDED`) đều có tương đương nghiệp vụ ở PP: provider bỏ chia sẻ, lưu trữ phòng, hết gói. (Đã có trong thiết kế.)

**Ảnh:**

- Logo và ảnh phòng đều lấy qua `GET /media/{imageId}`: công khai, không cần đăng nhập, không chữ ký.
- API trả 302 tới ảnh công khai, cache một năm; `imageId` không bao giờ dùng lại. Cổng API có giới hạn tần suất theo địa chỉ client.
- Ảnh bị xóa vẫn có thể hiện trên client đã cache cho tới khi cache hết.
- Khi tải lên: ảnh được nén về JPEG (logo 256×256, ảnh phòng cạnh dài 1280 px), tối đa 5 MB.

**Đối chiếu với draft:** Draft muốn gửi lại toàn bộ bản ghi với `listingVersion` tăng dần mỗi khi room, branch hoặc profile đổi. Squad 4 hiện có version riêng cho phòng và cho hồ sơ provider, chưa có một `listingVersion` chung, vì provider, branch, room và subscription thay đổi ở các service khác nhau. Squad 4 sẽ bổ sung `listingVersion` chung.

**Squad 4 sẽ làm:**

- Bổ sung `listingVersion` chung, tăng mỗi khi dữ liệu của phòng, branch, hồ sơ provider hoặc gói PMS đổi.
- Bổ sung số điện thoại công khai của provider. Không bổ sung `website`.

**Đề nghị / Cần thống nhất:** Quy tắc ảnh bìa (ảnh đầu là ảnh bìa) và số ảnh tối thiểu (xem mục 5, điểm 10).

### Câu 6. Tên và mô tả của khách sạn, phòng viết bằng ngôn ngữ gì?

**Trả lời của Squad 4:** Hiện Squad 4 chỉ hỗ trợ tiếng Anh. Tên và mô tả là một chuỗi chữ do provider nhập, không có field bản dịch, và Squad 4 chưa kiểm tra ngôn ngữ nội dung. Squad 4 sẽ bổ sung hỗ trợ chữ địa phương có dấu (ví dụ tiếng Pháp, tiếng Đức), và kiểm thử việc lưu, gửi các ký tự như é, ü, ß và dấu nháy đơn (') qua Kafka và PostgreSQL.

**Đối chiếu với draft:** Draft gửi UTF-8 và cho phép chữ địa phương. Hai bên không xung đột; Squad 4 sẽ kiểm chứng ký tự đặc biệt.

**Đề nghị / Cần thống nhất:** Bản dịch tiếng Anh cho nội dung địa phương: chưa có quyết định.

### Câu 7. Dự kiến có bao nhiêu khách sạn, bao nhiêu phòng, thay đổi thường xuyên cỡ nào?

**Trả lời của Squad 4:** Squad 4 chưa đo hoặc ước lượng số khách sạn, số phòng hay tần suất thay đổi. 

**Đối chiếu với draft:** Draft nêu máy PMS có 4 GB bộ nhớ nên cần ước tính tải; Squad 4 chưa có số để đưa vào.

**Đề nghị / Cần thống nhất:** Hai bên cần một kịch bản tải tối thiểu cho bản demo (số provider, số phòng chia sẻ, số lần cập nhật mỗi ngày). Squad 4 chưa cam kết con số nào.

### C. Tiền

### Câu 8. Hệ thống của bạn tính giá bằng tiền gì? Gửi giá bằng USD được không?

**Trả lời của Squad 4:** Tất cả giá phòng, quote, booking, payment và phí gói PMS của PP là USD. Squad 4 gửi được giá bằng USD. (Đã có trong thiết kế.)

**Đối chiếu với draft:** Khác ở biểu diễn. Ví dụ cùng một khoản 120 USD:

PP Squad 4 (số nguyên cent):

```json
{ "amountCents": 12000, "currency": "USD" }
```

Draft (chuỗi hai số lẻ):

```json
{ "currency": "USD", "value": "120.00" }
```

Hai bên chuyển đổi được (chia hoặc nhân 100), nhưng đây là ánh xạ cần thống nhất, không phải chuyển tự động. Ngoài ra Stripe có mức tối thiểu 0,50 USD cho một khoản thu nên PP không báo giá dưới 50 cent.

### Câu 9. Giá của bạn đã gồm những thuế và phí nào?

**Trả lời của Squad 4:** Squad 4 không tính thuế hay phí khác, vì đề không yêu cầu. Giá khách thấy là `totalAmount`, gồm giá phòng (`pricePerNight`) trừ giảm giá nếu có. Với khách của Squad 4, giảm giá được áp dụng khi membership là `PREMIUM`.

**Đối chiếu với draft:** Draft nêu `total` bằng `subtotal` và không giảm giá cho khách của squad khác. Khớp với PP ở chỗ khách không có membership thì trả giá gốc. Khác: `GetBookingQuote` của PP hiện bắt buộc có `membershipTier`, draft không có field này.

**Đề nghị / Cần thống nhất:** Khách của Squad 9 và 10 có membership không? Nếu có, hai bên cần gửi `membershipTier` cùng thông tin khách. Nếu không, cần quyết định ai điền `STANDARD` , xem mục 5, điểm 7.

### Câu 10. Chính sách hủy phòng và hoàn tiền của bạn ra sao?

**Trả lời của Squad 4:** Phòng của PP áp dụng quy tắc hủy của PP (Đã có trong thiết kế):

- `PENDING` được hủy bất cứ lúc nào.
- `APPROVED` chỉ được hủy nếu thời điểm khách bấm hủy (`requestedAt`) trước ngày **và giờ** nhận phòng của branch (theo múi giờ branch); lễ tân cũng theo cùng quy tắc. Sau đó là `CANCELLATION_NOT_ALLOWED` với `denyReason` `PAST_CHECKIN`.
- `CHECKED_IN`, `NO_SHOW`, `REJECTED` không được hủy (`denyReason` `INVALID_STATUS`).
- Booking đã `CANCELLED` mà bị hủy lần nữa không phải lỗi: trả `CANCELLED` kèm snapshot hiện tại, không hoàn tiền lần hai.
- Hoàn tiền luôn toàn phần, chỉ khi hủy trong hạn hoặc khi booking bị từ chối. Booking đã payout không hủy được, booking đã hủy không được payout.
- `requestedAt` không được muộn hơn thời điểm PP nhận và không quá 24 giờ trước đó.

**Đối chiếu với draft:** Draft áp dụng luật hủy của squad thu tiền (squad của khách), và khách sạn sở hữu phòng chấp nhận mọi yêu cầu hủy còn hiệu lực. Squad 4 thấy chưa hợp lý: booking thuộc PP của Squad 4 và yêu cầu hủy được chuyển về PP để xử lý, nên PP nên xử lý theo quy tắc của PP. Việc dùng luật của squad thu tiền chỉ hợp lý khi biết rõ ai giữ tiền và ai hoàn tiền, mà điều đó chưa rõ (Câu 11).

**Đề nghị / Cần thống nhất:** Squad 4 đề xuất: khi khách của squad khác hủy một booking của PP Squad 4, PMS chuyển yêu cầu hủy tới PP; PP xử lý theo quy tắc ở trên và trả kết quả (`CANCELLED`, hoặc `CANCELLATION_NOT_ALLOWED` kèm `denyReason`). Bên đang giữ tiền (Câu 11) hoàn tiền theo kết quả đó. Cách này ít thay đổi nhất cho Squad 4. Squad 9 và 10 cho biết có chấp nhận quy tắc hủy của PP không, và có cần hiển thị quy tắc này cho khách trước khi đặt không.

### Câu 11. Bạn có chấp nhận để squad của khách thu tiền, rồi thanh toán lại cho bạn sau không?

**Trả lời của Squad 4:** Chưa có quyết định. Mô hình `PARTNER_COLLECTED` chưa có trong thiết kế của Squad 4. Thiết kế hiện tại là: CP của Squad 4 thu tiền (capture PaymentIntent trên nền tảng Stripe dùng chung), PP xác minh khoản đó, giữ, chuyển cho provider khi duyệt, hoàn tiền khi từ chối hoặc hủy trong hạn, và payout tự động khi check-in hoặc no-show.

**Sơ đồ: dòng tiền hiện có của PP Squad 4** (cho khách của CP Squad 4; PP giữ tiền).

```mermaid
sequenceDiagram
  autonumber
  participant K as Khách
  participant CP as CP Squad 4
  participant ST as Stripe
  participant PP as PP Squad 4
  participant PV as Provider
  K->>CP: Thanh toán
  CP->>ST: Thu tiền (capture PaymentIntent)
  CP->>PP: CreateBooking (paymentIntentId)
  PP->>ST: Xác minh khoản đã thu
  Note over PP: PP giữ tiền, booking PENDING
  alt Lễ tân duyệt
    PP->>ST: Chuyển tiền cho provider
  else Từ chối, hoặc hủy trong hạn
    PP->>ST: Hoàn tiền toàn phần
  end
  Note over PP,PV: Check-in hoặc no-show: payout tự động theo từng booking
```

**Sơ đồ: dòng tiền theo draft `PARTNER_COLLECTED` của Squad 9/10** (squad của khách thu tiền, PP chỉ ghi nhận booking).

```mermaid
sequenceDiagram
  autonumber
  participant K as Khách
  participant SQ as Squad của khách
  participant PMS as PMS
  participant PP as PP Squad 4 (chủ phòng)
  K->>SQ: Thanh toán trên trang của squad đó
  SQ->>PMS: Yêu cầu đặt phòng
  PMS->>PP: Đặt phòng (không kèm giữ tiền)
  Note over PP: PP ghi nhận booking (luồng chính theo draft, không vẽ giữ tiền hay hoàn tiền)
  PP-->>PMS: Kết quả booking
  Note over PMS: Sổ đối soát: DUE từ ngày nhận phòng, NOT_DUE nếu bị từ chối hoặc hủy
  SQ-->>PP: Hai squad chuyển tiền với nhau ngoài hệ thống
```

Vướng mắc chính nằm ở Stripe, không nằm ở field:

- Mỗi provider của Squad 4 có một tài khoản Stripe (connected account) nằm dưới tài khoản nền tảng Stripe dùng chung của Squad 4. PP chỉ chuyển tiền từ tài khoản nền tảng đó sang các connected account đó.
- Squad 9 và 10 thu tiền trên Stripe sandbox của riêng họ. Khoản tiền đó không nằm trong tài khoản nền tảng của Squad 4, nên theo hiểu biết của Squad 4, PP không thể chuyển cho provider từ khoản đó. (Squad 4 chưa thử trên sandbox; cần kiểm tra.)
- Draft nói đối soát ngoài hệ thống nhưng chưa nói tiền của booking đối tác đi vào tài khoản của Squad 4 bằng cách nào.

**Đề xuất của Squad 4 (chưa phải thỏa thuận):** Squad giữ phòng tạo link thanh toán có thời hạn; squad của khách chuyển khách tới link đó để trả tiền. Với phòng của PP Squad 4, PP tạo link bằng Stripe Checkout trên tài khoản nền tảng của Squad 4. Nhờ đó tiền vào đúng nơi PP chuyển được cho provider, và các bước giữ tiền, hoàn tiền, payout giữ nguyên như hiện nay. PP đã dùng Stripe Checkout để thu phí gói PMS (Câu 12).

**Sơ đồ: đề xuất link thanh toán** (PP tạo link, khách trả trên trang Stripe của Squad 4).

```mermaid
sequenceDiagram
  autonumber
  participant K as Khách
  participant SQ as Squad của khách
  participant PMS as PMS
  participant PP as PP Squad 4
  participant ST as Stripe
  K->>SQ: Chọn phòng
  SQ->>PMS: Hỏi giá
  PMS->>PP: Hỏi giá
  PP-->>PMS: Giá (hiệu lực 15 phút, chưa giữ phòng)
  PMS-->>SQ: Giá
  SQ->>PMS: Khách xác nhận, xin link thanh toán
  PMS->>PP: Xin link thanh toán
  PP->>ST: Tạo Checkout Session (hết hạn cùng lúc quote)
  PP-->>PMS: Link thanh toán
  PMS-->>SQ: Link thanh toán
  SQ->>K: Chuyển khách tới link
  K->>ST: Trả tiền trên trang Checkout
  ST->>PP: Báo đã thu tiền
  alt Còn phòng
    PP->>PP: Giữ phòng, booking PENDING
    PP-->>PMS: Booking PENDING
  else Hết phòng hoặc quote hết hạn
    PP->>ST: Hoàn tiền toàn phần
    PP-->>PMS: REJECTED
  end
  PMS-->>SQ: Kết quả đặt phòng
  Note over PP,ST: Duyệt, hủy, hoàn tiền và payout giữ nguyên như hiện nay
```

Các điểm cần lưu ý:

- Stripe cho link (Checkout Session) hết hạn sau tối thiểu 30 phút và tối đa 24 giờ, trong khi quote chỉ có 15 phút. Squad 4 đề xuất PP hủy link khi quote hết hạn. Nếu khách vẫn trả đúng lúc đó thì booking bị từ chối và hoàn tiền như hiện nay (Câu 14).
- Phòng không được giữ trong lúc khách trả tiền; phòng được giữ sau khi PP nhận tin đã thu tiền.
- Squad của khách không thu tiền, không hoàn tiền và không cần sổ đối soát. Squad đó chỉ chuyển khách tới link và hiển thị kết quả nhận từ PMS.
- Squad 4 phải thêm: tạo link cho booking của đối tác, nhận tin Stripe báo đã thu tiền để tạo booking, và trả link qua PMS.

**Đề nghị / Cần thống nhất:** Squad 9 và 10 cho biết:

- Có chấp nhận chuyển khách sang link thanh toán của PP thay vì tự thu tiền không?
- PMS có thêm được message xin và trả link thanh toán không?
- Squad của khách có chấp nhận để khách trả tiền trên trang Stripe của Squad 4 không?

### Câu 12. Khách sạn của bạn có phải trả phí hàng năm để chia sẻ phòng không? Hạn và gia hạn thế nào?

**Trả lời của Squad 4:** Có. Provider trả 200 USD mỗi năm, thu qua Stripe sandbox (Checkout), khác với Premium của khách. Gói có ba trạng thái `PENDING_PAYMENT`, `ACTIVE`, `EXPIRED`; trạng thái và thời hạn hiển thị ở profile của provider. Phòng chỉ được chia sẻ khi gói còn `ACTIVE`. Gói có ngày hết hạn (`period_end`). Quy tắc chi tiết về giờ hết hạn, múi giờ và gia hạn hiện chưa có tài liệu; Squad 4 sẽ viết tài liệu cho các quy tắc này.

**Đối chiếu với draft:** Số tiền 200 USD mỗi năm khớp. Draft còn nêu giờ hết hạn (00:00 ngày sau `subscriptionValidTo`, theo múi giờ branch), cửa sổ gia hạn 30 ngày cuối và việc booking đã có khi gói hết hạn. Squad 4 chưa có document cho các quy tắc này và sẽ bổ sung.

### D. Đặt phòng

### Câu 13. Booking của bạn tự xác nhận hay lễ tân phải duyệt? Duyệt xong hệ thống có gửi kết quả ra ngoài không?

**Trả lời của Squad 4:** Lễ tân phải duyệt. Booking mới có trạng thái `PENDING`. Lễ tân duyệt thì booking thành `APPROVED`, từ chối thì thành `REJECTED`. `PENDING` không bao giờ tự hết hạn, nên phòng được giữ cho tới khi lễ tân quyết định. (Đã có trong thiết kế.)

Có gửi kết quả ra ngoài. Mỗi khi booking đổi trạng thái (tạo, duyệt, từ chối, check-in, no-show, hủy), PP gửi event kèm trạng thái mới của booking. Thông tin tiền gửi ở event riêng.

**Đối chiếu với draft:** Draft: `pms.reservation.outcome` gồm `outcomeId`, `pmsBookingId`, `bookingId`, `status` (`CONFIRMED` hoặc `CANCELLED`), `cancelledBy`, `reason` (≤500), `occurredAt`. Khớp gần:

| Draft | PP Squad 4 | Ghi chú |
|---|---|---|
| `outcomeId` | `messageId` (id của event) | Khớp |
| `reason` (≤500) | `cancelReason` (≤500 ký tự) | Khác tên |
| `cancelledBy` | `cancelledBy` | Giá trị `CUSTOMER` / `RECEPTIONIST` |
| `occurredAt` | `occurredAt` | Khớp |
| `status`: `CONFIRMED`, `CANCELLED` | `bookingStatus`: sáu trạng thái | `CHECKED_IN`, `NO_SHOW`, `REJECTED` không có trong draft (xem mục 4) |

**Đề nghị / Cần thống nhất:** Mapping trạng thái và việc có truyền `CHECKED_IN`/`NO_SHOW` cho đối tác hay không cần thống nhất; ví dụ ở Câu 1 là đề xuất mapping, chưa phải contract.

### Câu 14. Bạn có báo giá trước khi đặt không? Giá đó được giữ bao lâu, có giữ luôn phòng không?

**Trả lời của Squad 4:** Có (`GetBookingQuote`). Quote có hiệu lực 15 phút (`quoteExpiresAt`), PP lưu quote và đóng băng giá, giảm giá và tier. Quote **không giữ phòng**: phòng được kiểm lại và giữ khi `CreateBooking` đến. Hết phòng khi đó thì booking bị `REJECTED` với `rejectReason` `INSUFFICIENT_INVENTORY`. Một quote có thể gồm nhiều dòng phòng (`items`) trong cùng một branch và một lần lưu trú; mỗi dòng có `roomId` và `quantity`. (Đã có trong thiết kế.)

**Đối chiếu với draft:** Khớp: 15 phút, không giữ phòng, kiểm lại khi tạo booking. Khác ba điểm:

1. Quote một loại phòng của draft (`roomId`, `quantity` 1 đến 20, tối đa 30 đêm) so với quote nhiều dòng của PP. Schema PP không có trần 30 đêm hay 20 phòng; PP giới hạn số phòng không vượt số khách và đủ sức chứa (`ROOM_QUANTITY_EXCEEDS_GUESTS`, `CAPACITY_EXCEEDED`).
2. Draft: quote hết hạn vẫn được chấp nhận nếu khách đã trả trước khi hết hạn. PP: so thời điểm PP xử lý `CreateBooking` với `quoteExpiresAt`; nếu quá hạn thì booking bị `REJECTED(QUOTE_EXPIRED)` và hoàn tiền. Hai quy tắc khác nhau; không khớp rule hiện tại của PP.
3. Draft: hết phòng thì trả `NOT_ENOUGH_ROOMS` và squad thu tiền hoàn tiền. PP: trả `INSUFFICIENT_INVENTORY`, và trong mô hình hiện tại chính PP hoàn tiền.

**Đề nghị / Cần thống nhất:** Cần chốt quy tắc quote hết hạn (mục 5, điểm 3). Quyết định này liên quan trực tiếp tới Câu 17.

**Sơ đồ: luồng đặt phòng hiện có giữa CP Squad 4 và PP** (đây là interface hiện có, không phải luồng PMS; dùng để so với draft ở Câu 14 và 15).

```mermaid
sequenceDiagram
  autonumber
  participant CP as CP Squad 4
  participant PP as PP booking-service
  participant ST as Stripe
  participant RC as Lễ tân PP
  CP->>PP: GetBookingQuote (quoteSessionId, items, membershipTier)
  PP-->>CP: QUOTED (quoteId, quoteExpiresAt = +15 phút, chưa giữ phòng)
  CP->>ST: Thu tiền (capture PaymentIntent)
  CP->>PP: CreateBooking (cpOrderId, quoteId, paymentIntentId)
  PP->>ST: Xác minh PaymentIntent
  alt Hợp lệ và PP xử lý trước quoteExpiresAt, còn phòng
    PP->>PP: Giữ phòng, booking PENDING
    PP-->>CP: ACCEPTED (booking PENDING)
  else Không hợp lệ, quote hết hạn hoặc hết phòng
    PP->>PP: Ghi booking REJECTED (rejectReason)
    PP->>ST: Hoàn tiền toàn phần
    PP-->>CP: REJECTED (rejectReason)
  end
  RC->>PP: Duyệt booking
  PP-->>CP: Event BookingOutcomeChanged (APPROVED, full snapshot)
  PP-->>CP: Event PaymentOutcomeChanged (tiền)
```

**Sơ đồ: quy tắc quote hết hạn, draft so với PP hiện nay** (điểm cần thống nhất số 3 ở mục 5).

```mermaid
flowchart TB
  A["CreateBooking đến, khách đã trả tiền"] --> Q{"So sánh với quoteExpiresAt"}
  Q -->|"Draft Squad 9/10: khách trả trước hạn"| D1["Chấp nhận, kể cả khi quote đã hết hạn lúc xử lý"]
  Q -->|"PP hiện nay: thời điểm PP xử lý quá hạn"| P1["REJECTED QUOTE_EXPIRED, hoàn tiền toàn phần"]
  Q -->|"Cả hai: trước hạn"| OK["Kiểm lại phòng và sức chứa, rồi tạo booking"]
  D1 --> OK
```

### Câu 15. Nếu hệ thống nhận cùng một yêu cầu đặt phòng hai lần thì xử lý thế nào?

**Trả lời của Squad 4:** Mỗi `cpOrderId` (mã đơn do bên đặt tạo, tối đa 64 ký tự) chỉ tạo tối đa một booking. Nếu cùng một yêu cầu đến lần hai thì PP không tạo thêm booking:

- PP trả lại kết quả đã lưu của lần đầu, kể cả khi booking đó bị từ chối (`REJECTED`).
- Ngoại lệ: nếu lần đầu gặp lỗi tạm thời (`TEMPORARILY_UNAVAILABLE`, `INTERNAL_ERROR`) thì PP chưa lưu gì, nên gửi lại sẽ được xử lý như yêu cầu mới.
- Cùng `cpOrderId` nhưng nội dung khác thì PP trả lỗi `IDEMPOTENCY_CONFLICT`.
- Các yêu cầu của cùng một đơn được xử lý lần lượt, nên tạo, hủy và kiểm tra kết quả của một đơn không chạy song song.

(Đã có trong thiết kế.)

**Sơ đồ: luồng đầy đủ từ báo giá đến đặt phòng thành công, và chỗ PP chặn yêu cầu trùng** (interface hiện có giữa CP Squad 4 và PP, không phải luồng PMS).

```mermaid
sequenceDiagram
  autonumber
  participant K as Khách
  participant CP as CP Squad 4
  participant PP as PP booking-service
  participant ST as Stripe
  participant RC as Lễ tân PP
  K->>CP: Chọn phòng, ngày ở, số khách
  CP->>PP: GetBookingQuote (quoteSessionId, items, membershipTier)
  PP->>PP: Kiểm tra phòng và sức chứa, tính giá và giảm giá, lưu quote
  PP-->>CP: QUOTED (quoteId, quoteExpiresAt = +15 phút, chưa giữ phòng)
  K->>CP: Xác nhận và thanh toán
  CP->>ST: Thu tiền (capture PaymentIntent)
  CP->>PP: CreateBooking (cpOrderId, quoteId, providerId, customerId, customerName, paymentIntentId)
  opt CP không nhận được trả lời trong 10 giây
    CP->>PP: Gửi lại cùng cpOrderId, cùng nội dung (tối đa 2 lần)
    Note over PP: cpOrderId đã có kết quả thì trả lại kết quả đã lưu, không tạo booking thứ hai. Cùng cpOrderId nhưng nội dung khác thì trả IDEMPOTENCY_CONFLICT
  end
  PP->>ST: Xác minh PaymentIntent đã thu đúng số tiền
  PP->>PP: Kiểm tra quote chưa hết hạn, kiểm tra lại phòng và sức chứa
  alt Mọi kiểm tra đạt
    PP->>PP: Giữ phòng, tạo booking PENDING
    PP-->>CP: ACCEPTED (booking PENDING)
    CP-->>K: Đặt phòng thành công, chờ lễ tân duyệt
    RC->>PP: Duyệt booking
    PP-->>CP: Event BookingOutcomeChanged (APPROVED, snapshot đầy đủ)
    PP-->>CP: Event PaymentOutcomeChanged (trạng thái tiền)
  else Khoản thu không khớp, quote hết hạn hoặc hết phòng
    PP->>PP: Ghi booking REJECTED (rejectReason)
    PP->>ST: Hoàn tiền toàn phần
    PP-->>CP: REJECTED (rejectReason)
  end
```

Ghi chú về yêu cầu trùng trong sơ đồ: chỉ bước `CreateBooking` được gửi lại. Nếu lần đầu gặp lỗi tạm thời (`TEMPORARILY_UNAVAILABLE`, `INTERNAL_ERROR`) thì PP chưa lưu gì và lần gửi lại được xử lý như yêu cầu mới. Các trường hợp `REJECTED` và nhánh hết hạn quote được giải thích ở Câu 14.

**Đối chiếu với draft:** Nguyên tắc khớp với draft (`pmsBookingId` ↔ `cpOrderId`). Khác ở dữ liệu của yêu cầu đặt phòng. Ở PP, một lần đặt gồm hai bước: bước báo giá (`GetBookingQuote`) đã gửi đủ giá, ngày ở, số khách và phòng; bước `CreateBooking` chỉ cần sáu field dưới đây, phần còn lại PP lấy từ báo giá qua `quoteId`:

```json
{
  "cpOrderId": "o-55a1",
  "quoteId": "s1_50b890e1432247a79ec1794f801d732b",
  "providerId": "b8b35016-3be9-4303-9165-30440cb6ade1",
  "customerId": "a2",
  "customerName": "Andy Nguyen",
  "paymentIntentId": "pi_3QabcXYZ"
}
```

Các field draft mang (chỉ liệt kê tên, chưa phải thỏa thuận):

```json
{
  "pmsBookingId": "...",
  "roomId": "...",
  "checkIn": "2027-12-09",
  "checkOut": "2027-12-11",
  "quantity": 1,
  "adults": 2,
  "children": 0,
  "guest": { "...": "..." },
  "payment": { "...": "..." }
}
```

Draft không có `paymentIntentId`, trong khi PP hiện yêu cầu nó. Về định danh: PP chỉ có `cpOrderId` duy nhất trong phạm vi một bên đặt; để tránh trùng giữa hai squad cần khóa gồm cả squad gốc (ví dụ `requestingSquadCode` + `pmsBookingId`), việc đó thay đổi bảng booking của PP và chưa quyết định.

**Đề nghị / Cần thống nhất:** Khóa định danh và idempotency xuyên squad (mục 5, điểm 4). Squad 4 chưa cam kết thay đổi lược đồ booking của PP.

### Câu 16. Hệ thống của bạn thường mất bao lâu để trả lời một yêu cầu? Máy chủ có đồng bộ đồng hồ (NTP) không?

**Trả lời của Squad 4:** Squad 4 chưa đo thời gian trả lời thực tế. Thời gian chờ và số lần gửi lại hiện đặt trong contract giữa CP và PP:

```json
{
  "waitSeconds": {
    "searchRooms": 3,
    "getBookingQuote": 3,
    "bookingFacts": 3,
    "createBooking": 10,
    "cancelBooking": 10,
    "resolveBooking": 10
  },
  "maxResendsWithSameCorrelationId": 2,
  "searchReplyTargetSeconds": 2.5,
  "deadLetterAfterAttempts": 3
}
```

NTP: chưa cấu hình.

**Đối chiếu với draft:** Draft nêu PP trả lời trong 2 giây, PMS đợi 3 giây, gửi lại sau 1 giây, và `deadlineAt` bằng thời điểm gửi cộng 30 giây. PP hiện không có `deadlineAt`, và Squad 4 chưa cam kết 2 giây.

**Đề nghị / Cần thống nhất:** Thời gian đợi, số lần và lịch gửi lại giữa PMS và PP cần chốt cùng quy tắc quote (Câu 14).

### Câu 17. Nếu được hỏi về một booking mà hệ thống không có, bạn có chặn được việc booking đó được tạo muộn về sau không?

**Trả lời của Squad 4:** Hiện chưa có cơ chế `keyClosed` hay tombstone bền vững trong thiết kế. Hiện trạng:

- `CancelBooking` với `bookingId` không tồn tại trả lỗi cuối cùng `BOOKING_NOT_FOUND` (error, không phải outcome).
- `ResolveBooking` có `outcome: FOUND` hoặc `NOT_FOUND`. Chỉ khi không có booking **và** không có tiền đã thu thì mới `NOT_FOUND`. Nó không ghi bản ghi nào cho trường hợp này.
- Trường hợp đã thu tiền nhưng chưa có booking: PP **tạo** một booking `REJECTED(QUOTE_EXPIRED)` và **bắt đầu hoàn tiền**. Vì vậy `ResolveBooking` hiện có không phải là truy vấn trạng thái thuần túy và không nên dùng như vậy cho đối tác.
- `CreateBooking` đến muộn gặp `cp_order_id` đã có thì trả kết quả cũ, không hoàn tiền lần hai.
- `ResolveBooking` chỉ được gửi sau `quoteExpiresAt` cộng 1 phút. Theo quy tắc quote hiện tại, một `CreateBooking` đến sau đó sẽ bị từ chối vì quote hết hạn. Đây là lập luận từ thiết kế, chưa được kiểm chứng bằng thử nghiệm.

**Đối chiếu với draft:** Draft coi `BOOKING_NOT_FOUND` là cuối cùng chỉ khi `details.keyClosed: true` và yêu cầu khóa mã được lưu trước khi trả lời. Squad 4 chưa có việc đó. Nếu áp dụng quy tắc quote của draft ở Câu 14 (chấp nhận quote đã hết hạn nếu đã trả đúng hạn), thì sự an toàn nói trên không còn và cần tombstone. `BOOKING_IN_PROGRESS` của draft cũng không có trong contract PP; PP xử lý theo partition nên hủy và tạo của cùng một order không chạy đồng thời.

**Đề nghị / Cần thống nhất:** Đề xuất của Squad 4 (cần Squad 9 và 10 xác nhận):

1. Giữ quy tắc quote hiện có: quá `quoteExpiresAt` lúc PP xử lý thì từ chối. Nhờ đó sau khi quote hết hạn không thể có booking mới, nên "không có booking" là câu trả lời an toàn và không cần `keyClosed`.
2. Thêm một truy vấn chỉ đọc theo `pmsBookingId`, chỉ trả `FOUND` hoặc `NOT_FOUND`, không tạo booking và không hoàn tiền. Đối tác chỉ gọi sau khi quote hết hạn cộng 1 phút.
3. Hệ quả: yêu cầu đến PP sau hạn quote sẽ bị từ chối, và squad thu tiền tự hoàn tiền cho khách.

Đây là cách ít thay đổi nhất: không đổi bảng booking hay logic tiền hiện có của PP, và ít ảnh hưởng nhất tới CP Squad 4.

**Sơ đồ: `ResolveBooking` hiện có làm gì** (đây là lý do nó không phải truy vấn chỉ đọc, xem Câu 17).

```mermaid
flowchart TB
  S["ResolveBooking (cpOrderId, paymentIntentId)<br/>gửi sau quoteExpiresAt + 1 phút"] --> B{"Đã có booking?"}
  B -->|"Có"| F1["Trả FOUND kèm trạng thái hiện tại"]
  B -->|"Chưa"| C{"PaymentIntent đã thu tiền?"}
  C -->|"Đã thu"| W["PP ghi booking REJECTED QUOTE_EXPIRED<br/>và bắt đầu hoàn tiền toàn phần"]
  W --> F2["Trả FOUND"]
  C -->|"Chưa thu"| N["Trả NOT_FOUND<br/>(không có tombstone hay keyClosed)"]
```

### E. Dữ liệu khách và đánh giá

### Câu 18. Khách sạn của bạn cần những thông tin gì của khách để nhận phòng?

**Trả lời của Squad 4:** Hiện PP nhận từ CP Squad 4 `customerId` và `customerName` (họ tên đầy đủ, ≤150 ký tự), cùng số người lớn và trẻ em và ngày ở lấy từ quote. Màn chi tiết booking của lễ tân hiển thị họ tên và email của khách; email chưa có trong contract hiện tại với CP và sẽ được bổ sung. (Đã có trong thiết kế.)

Về pháp lý: cả Pháp và Đức đều yêu cầu khách sạn thu họ tên, ngày sinh, quốc tịch và địa chỉ của khách nước ngoài. Pháp không yêu cầu số hộ chiếu; Đức không yêu cầu số điện thoại di động và email. PP hiện chưa có ngày sinh, quốc tịch và địa chỉ của khách; Squad 4 cần ba thông tin này.

**Đối chiếu với draft:** Draft gửi bốn field của khách (cùng số khách và ngày ở; giá trị minh họa); không gửi mật khẩu, hộ chiếu, ngày sinh, dữ liệu thẻ hay tài khoản PayPal:

```json
{
  "fullName": "Andy Nguyen",
  "email": "andy@example.com",
  "phone": "+84 900 000 000",
  "countryCode": "VN"
}
```

PP hiện nhận:

```json
{
  "customerId": "a2",
  "customerName": "Andy Nguyen"
}
```

`fullName` ↔ `customerName`. Draft không có `customerId`, `dateOfBirth`, `nationality`, `address`. `email` chưa có trong contract với CP; `phone` và `countryCode` PP chưa có.

**Đề nghị / Cần thống nhất:** Vì hợp đồng PMS riêng với contract của CP, Squad 4 có thể điều chỉnh body cho phù hợp: chỉ `customerName` là bắt buộc, còn `customerId`, `email`, `phone`, `countryCode`, `dateOfBirth`, `nationality`, `address` là tùy chọn. Nếu thống nhất được, Squad 4 có thể sửa phần lưu snapshot thông tin khách của mỗi booking cho phù hợp (Câu 19).

Thông tin khách là dữ liệu nhạy cảm, và broker của Squad 4 hiện chưa dùng TLS (Câu 2). Squad 4 hỏi PMS và hai squad còn lại có cần mã hóa dữ liệu khách khi đi qua PMS không. Squad 4 đề xuất mã hóa từng field của khách bằng khóa công khai của PP: squad gửi mã hóa, PMS chỉ chuyển tiếp mà không đọc được, và chỉ PP giải mã bằng khóa riêng. Cách này không đòi Squad 4 đổi broker, nhưng cần thêm việc tạo và trao đổi khóa, và PMS không kiểm tra hay tìm theo các field đó được. Squad 4 chưa quyết định; đây là điểm cần thống nhất.

### Câu 19. Bạn có ràng buộc gì khi nhận, lưu và xóa dữ liệu khách của squad khác (ví dụ GDPR)?

**Trả lời của Squad 4:** Hiện PP lưu `customerId` và `customerName` cùng booking. Nếu thống nhất được ở Câu 18, Squad 4 có thể sửa phần lưu snapshot thông tin khách của mỗi booking cho phù hợp. 

Về xóa dữ liệu: đề bài không yêu cầu xóa dữ liệu khách, nên Squad 4 chưa triển khai chức năng này. Luật hai nước có quy định thời hạn giữ phiếu khai báo của khách nước ngoài: Pháp yêu cầu giữ 6 tháng; Đức yêu cầu giữ 1 năm và hủy trong vòng 3 tháng sau đó. Squad 4 đang hỏi giảng viên xem có cần xóa dữ liệu sau thời hạn đó không, và sẽ cập nhật khi có trả lời.

### Câu 20. Hệ thống của bạn có lưu đánh giá khách sạn không? Bạn có muốn nhận điểm mà khách Squad 9, 10 chấm cho khách sạn của bạn không?

**Trả lời của Squad 4:** PP không lưu và không tính điểm đánh giá (giảng viên yêu cầu PP không lưu hay tính thống kê đánh giá, CP sở hữu chúng). Khi cần hiển thị cho lễ tân hoặc xếp hạng sự kiện vùng, PP hỏi CP của Squad 4 qua interface hiện có (`GetRatingStats` một provider, `GetProviderRatings` theo lô) và không có bảng hay cache rating. Kết quả tìm phòng PP trả cũng không mang rating. (Đã có trong thiết kế.)

**Đối chiếu với draft:** Draft đề xuất PMS gửi `pms.rating.snapshot` tới PP với các field sau (giá trị minh họa):

```json
{
  "providerId": "b8b35016-3be9-4303-9165-30440cb6ade1",
  "partnerSquadCode": "SQUAD-9",
  "overallAverage": 4.3,
  "reviewCount": 128,
  "asOf": "2027-11-21T09:00:00Z"
}
```

Squad 4 nhận snapshot này: PMS gửi `providerId` kèm điểm trung bình (`overallAverage`) và số lượt đánh giá (`reviewCount`) là đủ.

**Đề nghị / Cần thống nhất:** PP dùng điểm từ PMS (nguồn của Squad 9 và 10) để hiển thị và để tính top 2 provider cho sự kiện vùng. Điểm của CP Squad 4 chỉ dùng cho luồng nội bộ của CP Squad 4, PP không dùng điểm đó cho các provider đối tác. Squad 4 không giao việc mới cho CP Squad 4.

## 4. Mapping trạng thái booking

**Sơ đồ: đề xuất mapping trạng thái booking** (mũi tên ghi trạng thái draft tương ứng; hai trạng thái cuối chưa có tương đương, cần quyết định).

```mermaid
stateDiagram-v2
  direction LR
  [*] --> PENDING: CreateBooking hợp lệ
  [*] --> REJECTED: Từ chối ngay khi tạo
  PENDING --> APPROVED: Lễ tân duyệt
  PENDING --> REJECTED: Lễ tân từ chối
  PENDING --> CANCELLED: Hủy bất cứ lúc nào
  APPROVED --> CANCELLED: Hủy trước ngày và giờ nhận phòng
  APPROVED --> CHECKED_IN: Lễ tân check-in
  APPROVED --> NO_SHOW: Lễ tân đánh dấu no-show
  note right of PENDING: Draft PENDING_APPROVAL
  note right of APPROVED: Draft CONFIRMED
  note right of CANCELLED: Draft CANCELLED
  note right of REJECTED: Draft CANCELLED, cần thống nhất
  note right of CHECKED_IN: Chưa có trong draft
  note right of NO_SHOW: Chưa có trong draft
```

## 5. Các quyết định cần ba bên chốt

Sắp theo mức ảnh hưởng. "Đề xuất của Squad 4" chưa phải cam kết cho tới khi các bên đồng ý.

1. **Phạm vi và ownership.** Draft chia PMS thành bốn phần: đăng phòng chia sẻ (Squad 10), tìm phòng (Squad 9), chuyển yêu cầu đặt phòng (Squad 9) và chia sẻ đánh giá (Squad 10). _Đề xuất của Squad 4:_ PP Squad 4 chỉ làm phía khách sạn: đăng phòng và nhận, xử lý yêu cầu đặt phòng của đối tác. Squad 4 không nhận phần nào trong bốn phần của PMS. _Các bên:_ Squad 4, 9, 10.

2. **Mô hình thanh toán (Câu 11).** _Đề xuất của Squad 4:_ squad giữ phòng tạo link thanh toán có thời hạn; squad của khách chuyển khách tới link để trả. Với phòng của Squad 4, PP tạo link bằng Stripe Checkout, nên tiền vào tài khoản của Squad 4 và các bước giữ tiền, hoàn tiền, payout giữ nguyên. Cần Squad 9 và 10 đồng ý, và PMS thêm tin xin và trả link. _Các bên:_ Squad 4, 9, 10.

3. **Hiệu lực quote (Câu 14).** _Đề xuất của Squad 4:_ giữ quy tắc hiện có: so thời điểm PP xử lý với `quoteExpiresAt`; link thanh toán hết hạn cùng lúc với quote. _Các bên:_ Squad 4, 9, 10.

4. **Định danh và idempotency (Câu 15).** _Đề xuất của Squad 4:_ khóa gồm squad gốc và mã đặt; gửi lại dùng cùng mã. Squad 4 chưa cam kết đổi lược đồ booking. _Các bên:_ Squad 4, 9, 10.

5. **Recovery khi không rõ kết quả (Câu 16, 17).** _Đề xuất của Squad 4:_ giữ quy tắc quote hiện có và thêm một truy vấn chỉ đọc theo `pmsBookingId`; không cần `keyClosed`. _Các bên:_ Squad 4, 9.

6. **Broker và bảo mật (Câu 2, 18).** _Đề xuất của Squad 4:_ PMS nối bằng tài khoản riêng, ACL chỉ cho topic `pms.*`, chỉ mở cổng cho dải địa chỉ PMS; TLS/SASL chưa có kế hoạch. Mã hóa field dữ liệu khách bằng khóa công khai của PP là một lựa chọn, chưa quyết định. _Các bên:_ Squad 4, 9, 10.

7. **Envelope và adapter (Câu 1, 9).** _Đề xuất của Squad 4:_ Squad 4 giữ envelope hiện có; PMS viết adapter. Cần xác nhận ai điền `membershipTier`. _Các bên:_ Squad 4, 9, 10.

8. **Rating (Câu 20).** _Đề xuất của Squad 4:_ PP nhận `pms.rating.snapshot` (provider, điểm trung bình, số lượt) từ Squad 9/10 để hiển thị và tính top 2 provider; điểm của CP Squad 4 chỉ dùng cho luồng nội bộ của CP Squad 4. _Các bên:_ Squad 4, 9, 10.

9. **Dữ liệu khách (Câu 18, 19).** _Đề xuất của Squad 4:_ `customerName` bắt buộc, các field còn lại tùy chọn. Cần xác nhận với giảng viên có phải xóa dữ liệu sau thời hạn lưu theo luật Pháp và Đức không. _Các bên:_ Squad 4, 9, 10.

10. **Dữ liệu listing (Câu 3, 5, 6).** Squad 4 sẽ làm: hàm ghép/tách mã nước và thành phố, `listingVersion`, số điện thoại công khai, hỗ trợ chữ có dấu. Squad 4 không thêm `website`. `subscriptionValidTo` lấy từ `period_end`; cần thống nhất đó là ngày cuối còn hiệu lực hay ngày hết hạn. Còn cần thống nhất quy tắc ảnh bìa. _Các bên:_ Squad 4, 10.

11. **Quy tắc hủy (Câu 10).** _Đề xuất của Squad 4:_ yêu cầu hủy booking của PP Squad 4 được xử lý theo quy tắc của PP; bên giữ tiền hoàn tiền theo kết quả. _Các bên:_ Squad 4, 9, 10.

12. **Điểm khác.** Câu 7: kịch bản tải tối thiểu cho bản demo.

## 6. Các đề xuất Squad 4 có thể không thực hiện

Danh sách này là dự kiến của Squad 4, chưa phải quyết định cuối.

| Đề xuất trong draft | Dự kiến của Squad 4 | Lý do và cách thay thế |
| --- | --- | --- |
| `provider.website` | Không thêm | Phải thêm field mới; PMS nên để tùy chọn (Câu 5) |
| `deadlineAt` | Không dùng | PP đã có thời gian chờ riêng trong contract (Câu 16) |
| `keyClosed` và tombstone | Không làm | Câu 17 đề xuất cách thay thế ít thay đổi hơn |
| Sổ đối soát DUE/NOT_DUE | Không thuộc PP | Nếu dùng link thanh toán của PP thì không cần sổ này (Câu 11) |
| `PARTNER_COLLECTED` | Đề xuất thay bằng link thanh toán của PP | Squad 4 chưa nhận mô hình khác (Câu 11) |
| Luật hủy của squad thu tiền | Đề xuất dùng luật của PP | Yêu cầu hủy được chuyển về PP xử lý (Câu 10) |
| TLS và SASL/SCRAM | Chưa có kế hoạch | Đề không yêu cầu; ACL theo topic vẫn cần (Câu 2) |

## Phụ lục A. Ví dụ định dạng thành phố

Danh sách đầy đủ gồm 193 thành phố. Mỗi thành phố có định dạng:

```json
{
  "countryCode": "FR",
  "cityCode": "LYS",
  "name": "Lyon",
  "timezone": "Europe/Paris"
}
```
