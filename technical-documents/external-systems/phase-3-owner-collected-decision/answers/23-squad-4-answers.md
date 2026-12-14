---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Squad 4 trả lời tin 19]
status: draft
created: 2026-12-13
updated: 2026-12-13
---
# Squad 4 gửi Team 17 (Squad 9) — trả lời tin 19

> Bản nháp chưa gửi. Mục 2 áp dụng cho cả ba squad theo đề xuất của Squad 4. Team 20 chưa xác nhận. Các điểm ở mục 3 vẫn đang được rà soát.

Chào Team 17,

Cảm ơn các bạn đã phản hồi tin 12. Nhờ Team 17 rà soát bản nháp thanh toán ở mục 2 bên dưới để đưa vào phần 2, mục 3 và 8 của hợp đồng chung.

## 1. Mã lỗi và số khách

Squad 4 đồng ý với mục 1.1 của tin 19. Khi số người lớn hoặc trẻ em ở lệnh tạo khác báo giá, PP giữ `VALIDATION_FAILED` nội bộ và trả `QUOTE_MISMATCH` với `retryable = false` cho Relay qua PMS-API-13. CP cần xin báo giá mới. Trường hợp lệch số khách dùng lại mã hiện có.

Ví dụ, báo giá cho 3 người lớn và 1 trẻ em, lệnh tạo gửi 4 người lớn và 0 trẻ em. Dù tổng vẫn là 4, PP từ chối trước khi giữ phòng hoặc sử dụng phiên thanh toán. Nếu đã thu tiền mà phiên không được dùng, PP xử lý theo mục 3.6.

**Đề xuất cách trả lỗi cho Relay.** PP giữ `VALIDATION_FAILED` trong nội bộ. Với yêu cầu có thể trả lời, các lỗi sau đều trả `ERROR`, `payload = null`, `retryable = false`.

| Trường hợp | Mã gửi Relay | Phạm vi |
|---|---|---|
| Phòng, squad, ngày, số lượng phòng hoặc số khách khác báo giá | `QUOTE_MISMATCH` | Theo tin 19 §1.1 |
| Tên khách hoặc phiên thanh toán không khớp báo giá, hoặc đơn đã gắn với báo giá khác | `QUOTE_MISMATCH` | Đề xuất mở rộng cho dữ liệu đúng định dạng nhưng sai liên kết |
| URL không hợp lệ, thiếu thông tin bắt buộc, số khách sai định dạng, sai mode hoặc phiên đã kết thúc mà chưa thanh toán | `INVALID_REQUEST` | Mã đề xuất cho đầu vào không hợp lệ, chờ Team 17 xác nhận |

Khoản thực thu sai số tiền hoặc loại tiền vẫn dùng `PAYMENT_MISMATCH`. Nếu PP chưa xác minh xong và còn hạn, giữ `TEMPORARILY_UNAVAILABLE` để thử lại. Nhờ Team 17 xác nhận phạm vi mở rộng của `QUOTE_MISMATCH` và mã đầu vào đang dùng cho báo giá và tạo booking. Nếu đã có mã tương đương, Squad 4 sẽ dùng mã đó.

## 2. Bản nháp hợp đồng thanh toán chung cho Squad 4, 9 và 10

Với mọi phòng đặt qua PMS, **PP chủ phòng** tạo link, thu tiền, xác minh khoản thu và chịu trách nhiệm hoàn tiền. CP đưa khách đến trang thanh toán của PP. Booking Relay chuyển tiếp dữ liệu. CP và Relay không thu hay hoàn tiền. `OWNER_COLLECTED` cho biết ai thu tiền. PP trả giá trị này ngay khi báo giá, trước khi khách thanh toán.

Ba ví dụ dưới đây dùng cùng một đơn của CP Squad 9 đặt phòng của PP Squad 4. JSON chỉ trích các trường liên quan đến thanh toán. Khi đổi bên chủ phòng, quy tắc và vị trí các trường giữ nguyên.

**Luồng từ báo giá đến kết quả đặt phòng.** Ví dụ dưới đây dùng đơn 480 USD cho 4 người lớn, không có trẻ em. Khách thanh toán trên Stripe của PP Squad 4. Nhánh hết phòng tương ứng với JSON ở mục 2.3.

```mermaid
sequenceDiagram
    autonumber
    actor Guest as Khách
    participant CP as CP Squad 9
    participant Relay as PMS Relay
    participant PP as PP Squad 4
    participant S as Stripe

    Note over CP,PP: 2.1 · Báo giá chưa giữ phòng
    Guest->>CP: Chọn phòng, ngày ở và số khách
    CP->>Relay: Xin báo giá với orderId, số khách, successUrl và cancelUrl
    Relay->>PP: quote.request theo roomId
    PP->>PP: Kiểm tra yêu cầu và hai URL theo CP và môi trường
    PP->>S: Tạo Checkout Session cho 480 USD với hai URL
    break Không tạo được link
        PP-->>Relay: BOOKING_UNAVAILABLE, retryable = true
        Relay-->>CP: Có thể gửi lại cùng yêu cầu báo giá
    end
    S-->>PP: Phiên Checkout và paymentUrl
    PP->>PP: Gắn phiên với CP, orderId, quoteId, giá và hạn báo giá
    PP-->>Relay: quote.response · OK, 480 USD, expiresAt và thông tin thanh toán
    Relay-->>CP: Chuyển quoteId, mode, paymentUrl, UUID và luật hủy
    CP->>CP: Lưu báo giá và UUID cùng đơn, hiển thị luật hủy
    CP-->>Guest: Mở paymentUrl
    Guest->>S: Truy cập Checkout
    break Khách rời Checkout qua cancelUrl
        S-->>Guest: Chuyển về cancelUrl
        Guest->>CP: Mở trang quay về
        Note over Guest,CP: Không tạo hay hủy booking. Link vẫn mở theo mục 3.2.
    end

    Note over CP,S: 2.2 · Lệnh tạo có thể đến trước webhook
    Guest->>S: Thanh toán 480 USD
    par Thông báo độc lập với trình duyệt
        opt Webhook đến sớm
            S-->>PP: Webhook thanh toán
            PP->>PP: Xác minh khoản thu và thời điểm trả tiền
        end
    and Trình duyệt quay về CP
        S-->>Guest: Chuyển về successUrl
        break Khách đóng tab trước khi về CP
            Note over CP,PP: Không có lệnh tạo. PP đối soát khoản đã thu theo mục 3.6.
        end
        Guest->>CP: Mở trang kết quả
        break Đơn đã được thay thế
            Note over CP,Relay: Không gửi create cho đơn cũ. PP đối soát theo mục 3.6.
        end
        CP->>Relay: Tạo với quoteId, mode, paymentSessionId và số khách đã lưu
        Relay->>PP: create.request theo pmsBookingId với deadlineAt
    end
    PP->>PP: Kiểm tra khóa, báo giá, số khách và phiên thanh toán
    opt Lệnh mới hợp lệ nhưng chưa có xác nhận khoản thu
        PP->>S: Tra cứu thanh toán khi webhook chưa đến
        S-->>PP: Kết quả nếu có
    end
    opt Chưa xác minh được và còn hạn
        PP-->>Relay: TEMPORARILY_UNAVAILABLE, retryable = true
        PP->>PP: Tự tiếp tục cùng lệnh, giữ nguyên deadlineAt
    end

    Note over CP,PP: 2.3 · PP kiểm tra kết quả đã lưu trước khi quyết định ghi mới
    alt Đã có kết quả cuối cho cùng lệnh
        PP-->>Relay: Trả lại kết quả đã lưu
    else Chưa quyết định khi đã quá deadlineAt cộng 5 giây
        PP-->>Relay: BOOKING_NOT_FOUND với createFailureCode, retryable = false
    else Đã thu tiền nhưng báo giá hoặc khoản thu không hợp lệ
        PP-->>Relay: Mã từ chối theo mục 2.3 và details.refunded
    else Đã xác minh hợp lệ nhưng hết phòng khi ghi
        PP->>PP: Ghi nhận từ chối và xử lý hoàn tiền
        PP-->>Relay: NOT_ENOUGH_ROOMS, refunded=false, REFUND_PENDING v2
    else Hợp lệ, còn hạn và còn phòng
        PP->>PP: Giữ phòng, tạo booking và ghi nhận phiên đã dùng
        PP-->>Relay: OK · PENDING_APPROVAL
    end
    Relay-->>CP: Chuyển kết quả cuối cho đúng đơn
    CP-->>Guest: Hiển thị kết quả, không thu tiền lần nữa
    opt Lễ tân quyết định sau khi booking đã tạo
        PP-->>Relay: pms.reservation.outcome · CONFIRMED hoặc CANCELLED
        Relay-->>CP: Cập nhật trạng thái booking
    end
```

`expiresAt` dùng để xét khách trả tiền có đúng hạn. `deadlineAt` giới hạn thời gian PP được ghi booking lần đầu. Nếu PP đã thu tiền nhưng không tạo được booking, PP chịu trách nhiệm hoàn tiền. Mục 3.4 mô tả đề xuất báo tiếp kết quả thanh toán cho CP.

### 2.1. Báo giá · `pms.reservation.quote.response`

**PP chủ phòng → Relay · Kafka key `roomId`.** Mọi yêu cầu báo giá phải có `payload.guests.adults` (số nguyên ≥ 1) và `payload.guests.children` (số nguyên ≥ 0). Không có trẻ em vẫn gửi 0. PP lưu riêng hai số cùng `orderId` và báo giá. Báo giá chưa giữ phòng.

Khi `status = OK`, Relay chuyển nguyên các trường dưới đây cho CP. Ví dụ 2.1 và 2.2 chỉ trích các trường liên quan của đơn O1 (`4d1c7e90-3a52-4b86-9f0e-c2a8d5e1b673`), báo giá Q1 và phiên R1. Các ví dụ dùng bản nháp ở mục 3.3–3.5.

| Trường bắt buộc | Kiểu | Quy tắc |
|---|---|---|
| `quoteId` | UUID | PP cấp cho báo giá này. |
| `payment.mode` | string | Giá trị duy nhất hiện tại là `OWNER_COLLECTED`. |
| `paymentUrl` | URL HTTPS | CP chuyển khách đến đúng URL này. |
| `cancellationPolicy` | string | Văn bản có nội dung do PP cung cấp. CP hiển thị nguyên văn trước khi khách thanh toán. |
| `paymentSessionId` | UUID | CP lưu cùng `quoteId`, `orderId` và mode trước khi chuyển trang. Lấy trực tiếp từ báo giá, không tách từ URL. |

```json
{
  "status": "OK",
  "payload": {
    "quoteId": "50b890e1-4322-47a7-9ec1-794f801d732b",
    "total": { "currency": "USD", "value": "480.00" },
    "expiresAt": "2026-12-13T09:15:01Z",
    "payment": { "mode": "OWNER_COLLECTED" },
    "paymentUrl": "https://checkout.example/pay/link-104",
    "cancellationPolicy": "Bạn có thể hủy bất kỳ lúc nào khi đặt phòng còn chờ duyệt. Sau khi được xác nhận, bạn chỉ có thể hủy trước giờ nhận phòng theo giờ địa phương của nơi lưu trú. Nếu hủy đúng điều kiện, bạn được hoàn toàn bộ số tiền đã thanh toán.",
    "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065"
  }
}
```

Mỗi đơn của một CP chỉ có tối đa một báo giá thành công kèm link. Gửi lại cùng yêu cầu thì nhận lại cùng báo giá, hạn, mode, link và mã phiên. Khi thay báo giá, CP dùng đơn mới theo mục 3.3. Nếu không tạo được link, PP trả `ERROR`, `payload = null`, `BOOKING_UNAVAILABLE`, `retryable = true`. Không trả báo giá thiếu thông tin thanh toán.

### 2.2. Tạo booking · `pms.reservation.create.request`

**Relay → PP chủ phòng · Kafka key `pmsBookingId`.** CP phải gửi lại đúng `quoteId`, `payment.mode` và `paymentSessionId` từ báo giá. Relay giữ nguyên ba giá trị này và gửi `deadlineAt` trong envelope. PP đối chiếu riêng `payload.adults` và `payload.children` với hai số đã lưu. Ví dụ dưới đây dùng báo giá cho 4 người lớn và 0 trẻ em.

```json
{
  "payload": {
    "pmsBookingId": "pms-order-104",
    "quoteId": "50b890e1-4322-47a7-9ec1-794f801d732b",
    "adults": 4,
    "children": 0,
    "payment": { "mode": "OWNER_COLLECTED" },
    "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065"
  }
}
```

`payment` chỉ chứa `mode`. Bỏ `payment.status`, `payment.amount`, `payment.capturedAt` và `payment.collectedBySquadCode` của luồng cũ. Không gửi lại `paymentUrl`. Nếu thiếu hoặc sai mode, PP từ chối trước khi giữ phòng hoặc sử dụng phiên.

PP tra đơn từ báo giá và kiểm tra phiên chưa dùng, đúng CP, đơn, báo giá, số tiền và loại tiền. PP tự xác minh thời điểm thanh toán thành công. Khách quay lại trang CP chưa đủ để kết luận đã trả tiền. Nếu khách trả vào hoặc trước `expiresAt`, lệnh tạo có thể đến sau mốc đó nhưng vẫn phải đáp ứng hạn xử lý ban đầu và các điều kiện giữ phòng.

### 2.3. Kết quả tạo · `pms.reservation.create.response`

**PP chủ phòng → Relay · Kafka key `pmsBookingId`.** Phản hồi giữ nguyên key và `correlationId` của lệnh tạo, kể cả khi `payload = null`.

| Tình huống | Kết quả |
|---|---|
| Đã tạo booking | `OK`, `payload.status = PENDING_APPROVAL`. CP không thu thêm. |
| Chưa xác minh được khoản thu, vẫn còn hạn xử lý | `ERROR`, `TEMPORARILY_UNAVAILABLE`, `retryable = true`. Khi gửi lại, giữ nguyên key, dữ liệu và `deadlineAt`. |
| Số khách hợp lệ nhưng lệch báo giá | `ERROR`, `QUOTE_MISMATCH`, `retryable = false`. Cần báo giá mới theo mục 1. |
| PP đã nhận tiền nhưng từ chối vì một trong các lý do dưới đây | `ERROR`, `retryable = false`. Bắt buộc có `error.details.refunded` kiểu boolean. |

| Lý do từ chối sau khi thu tiền | `error.code` |
|---|---|
| Khách trả sau `expiresAt` | `QUOTE_EXPIRED` |
| Khách trả đúng hạn nhưng đối soát đã ghi nhận từ chối trước lệnh tạo khớp | `QUOTE_EXPIRED` kèm `details.reason = UNUSED_PAYMENT_RECOVERED` (mục 3.6) |
| Báo giá đã bị thay thế | `QUOTE_SUPERSEDED` |
| Hết phòng khi tạo booking | `NOT_ENOUGH_ROOMS` |
| Số tiền hoặc loại tiền khác báo giá | `PAYMENT_MISMATCH` |

Mọi phản hồi `ERROR` có `payload = null`. Ở nhánh hết phòng, PP đang hoàn tiền khi lưu phản hồi đầu tiên. CP nhận `REFUNDED` v3 sau đó qua sự kiện ở mục 3.4. Gửi lại lệnh tạo vẫn nhận phản hồi v2 dưới đây.

```json
{
  "status": "ERROR",
  "payload": null,
  "error": {
    "code": "NOT_ENOUGH_ROOMS",
    "message": "No rooms remain. Refund pending.",
    "retryable": false,
    "details": {
      "refunded": false,
      "refund": { "amount": { "currency": "USD", "value": "480.00" }, "status": "REFUND_PENDING", "version": 2 }
    }
  }
}
```

PP chỉ trả `refunded = true` nếu đã xác nhận hoàn tiền khi lưu kết quả từ chối lần đầu. Nếu chưa có xác nhận, PP trả `false` và tiếp tục xử lý. Gửi lại cùng lệnh nhận lại kết quả đã lưu, không tạo thêm booking hay hoàn lần hai.

**Phạm vi đang rà soát.** UUID và luật hủy là bắt buộc trong bản nháp này. Nhờ Team 17 xác nhận thời điểm đổi đồng bộ và cách xử lý link cũ nếu còn hiệu lực. Hai URL ở mục 3.2 thuộc yêu cầu báo giá. Nhờ Team 17 xác nhận đầu mối cập nhật yêu cầu báo giá, phản hồi hủy và outcome.

## 3. Bảy câu hỏi trong tin 19

### 3.1. Đóng phiên khi báo giá hết hạn

**Vấn đề Team 18 và Team 19 nêu:** Relay đã lưu lời từ chối cuối, nhưng khách vẫn trả trên tab Stripe cũ. Khoản đó không còn lệnh tạo nào dùng được.

**Hướng giải quyết của Squad 4: giữ PP không đóng phiên, và xử lý khoản đó bằng luật đối soát đã thống nhất ở tin 11 và 12.**

1. Khoản trả chưa có lệnh tạo dùng được là khoản chưa dùng. Mốc đối soát là một phút sau `max(paid_at, expiresAt)`.
2. Đến mốc đó PP kiểm tra kết quả đã lưu. Nếu đơn chưa có quyết định và đối soát ghi nhận từ chối trước, PP bắt đầu hoàn đủ. Kết quả đã ghi được giữ nguyên. Cách trả mã cho lệnh tạo đến muộn nằm ở mục 3.6.
3. Khi không có lệnh tạo nào để trả lời, PP đề xuất báo kết quả hoàn qua sự kiện ở mục 3.4.

Ví dụ, báo giá hết hạn 09:15. Relay từ chối lúc 09:10 trước khi chuyển lệnh tạo đến PP. Khách trả trên tab cũ lúc 09:12. Lúc 09:16 PP bắt đầu đối soát. Nếu khoản thu chưa dùng và chưa có quyết định tại PP, PP ghi nhận từ chối và yêu cầu hoàn đủ. Thời điểm khách nhận được tiền phụ thuộc vào quá trình hoàn tiền.

Lý do không đóng phiên: lệnh đóng phiên không thể bảo đảm xong đúng từng giây và là thêm một lần gọi Stripe có thể lỗi, trong khi luật hoàn đã bao cả ca này. Cái giá là khách có thể trả rồi mới bị hoàn. Nếu ba squad vẫn muốn khách không trả cho báo giá đã hết hạn, Squad 4 làm được bằng [API đóng phiên](https://docs.stripe.com/api/checkout/sessions/expire) của Stripe (Stripe [chỉ cho đặt hạn tự động từ 30 phút](https://docs.stripe.com/api/checkout/sessions/create#create_checkout_session-expires_at), dài hơn hạn 15 phút của báo giá). Khi đó luật `paid_at` và luật hoàn vẫn phải giữ để bắt các khoản trả rơi vào khe hở lúc đóng.

PP dùng `created` của sự kiện `payment_intent.succeeded` đã xác minh làm `paid_at`. Ví dụ, báo giá hết hạn lúc 09:15:00.

| Stripe ghi nhận thanh toán | Cách xử lý |
|---|---|
| 09:15:00 | Trả đúng hạn. PP vẫn xét lệnh tạo nếu phiên chưa dùng và các điều kiện khác còn đạt, kể cả khi webhook đến muộn. |
| 09:15:01 | Trả muộn. PP từ chối với `QUOTE_EXPIRED` và hoàn đủ, kể cả khi phiên vẫn còn mở. |

### 3.2. Hai địa chỉ quay về

Squad 4 đồng ý thay `returnUrl` bằng `successUrl` và `cancelUrl`, cả hai bắt buộc khi gửi yêu cầu báo giá. PP chuyển hai địa chỉ này cho Stripe và không thêm mã phiên vào địa chỉ nào.

**Hai URL phải dẫn đến hai đích khác nhau.** Sau khi kiểm tra đăng ký theo mục 3.7, PP so sánh phần gốc, đường dẫn và chuỗi truy vấn. PP bỏ qua chữ hoa/thường của tên miền, cổng HTTPS mặc định `:443` và phần sau dấu `#`. Nếu hai đích trùng nhau, PP trả lỗi đầu vào theo mục 1 trước khi tạo phiên.

| Ví dụ trên cùng tên miền HTTPS đã đăng ký | Kết quả |
|---|---|
| `/paid` và `/cancelled` | Chấp nhận |
| `/return?result=paid` và `/return?result=cancelled` | Chấp nhận |
| `/return#paid` và `/return#cancelled` | Từ chối |
| `https://cp.example/return` và `https://cp.example:443/return` | Từ chối |

- CP chỉ khởi tạo lệnh đặt khi khách quay về qua `successUrl` và đơn vẫn còn hiệu lực, chưa bị thay thế. PP vẫn tự xác minh khoản thu, vì việc quay về không chứng minh đã trả tiền.
- Quay về qua `cancelUrl` không tạo booking và cũng không hủy booking. Link vẫn mở, nên khách có thể quay lại trả tiền.
- Nếu khách đã trả rồi đóng tab, hoặc trả sau khi quay về qua `cancelUrl`, áp dụng mục 3.6.

### 3.3. Mã tham chiếu thanh toán

Squad 4 đồng ý dùng **một mã tham chiếu do PP cấp**. Giữ tên `paymentSessionId` và dùng UUID như mục 2. Trong sơ đồ, R1 là UUID viết tắt. CP lưu R1 từ báo giá và gửi lại nguyên giá trị, không cần đọc URL hay xử lý `paymentIntentId`.

```mermaid
sequenceDiagram
    participant CP
    participant Relay as PMS Relay
    participant PP as PP chủ phòng
    participant S as Stripe
    CP->>Relay: Xin báo giá cho đơn O1
    Relay->>PP: Chuyển yêu cầu O1
    PP->>S: Tạo phiên cho báo giá Q1
    S-->>PP: cs_123 và paymentUrl
    PP->>PP: Gắn R1 với CP, O1, Q1 và cs_123
    PP-->>Relay: Q1, paymentUrl, paymentSessionId = R1
    Relay-->>CP: Q1, paymentUrl, paymentSessionId = R1
    CP->>S: Chuyển khách đến paymentUrl
    par Khách quay về CP
        CP->>CP: Kiểm tra O1 chưa bị thay thế
        CP->>Relay: Tạo booking với Q1 và R1 của đơn còn hiệu lực
        Relay->>PP: Chuyển lệnh tạo
    and Stripe xác nhận khoản thu
        S-->>PP: Webhook cho cs_123 và pi_456
    end
    PP->>PP: Đối chiếu R1 và xác minh thanh toán trước khi giữ phòng
```

Hai nhánh có thể đến theo bất kỳ thứ tự nào. PP kiểm tra đúng CP, đơn, báo giá, số tiền và loại tiền. Việc khách quay về CP chưa chứng minh khách đã trả tiền.

**Squad 4 đồng ý với Team 19 về một phiên cho mỗi đơn.** Với cùng CP và `orderId`, PP chủ phòng chỉ cấp tối đa một báo giá thành công kèm một phiên thanh toán. Nhờ Team 17 xác nhận các CP đối tác có thể kiểm soát việc thay đơn như sau.

| Tình huống | Trách nhiệm của CP đối tác và PP chủ phòng |
|---|---|
| Mất phản hồi hoặc gửi lại do lỗi mạng | CP và Relay giữ nguyên đơn, nội dung và `correlationId`. PP trả lại cùng báo giá, hạn, link và mã phiên. |
| Khách đổi ngày, phòng, số khách hoặc thông tin định danh, kể cả khi giá không đổi | Nếu chưa xếp hàng tạo booking, CP đánh dấu O1 đã được thay thế và dùng O2 để xin báo giá mới. PP từ chối cấp báo giá khác dưới O1. |
| Báo giá hết hạn | Nếu cần thanh toán lại, CP thay đơn theo cùng quy tắc. Khoản đã trả đúng hạn cho đơn còn hiệu lực vẫn được xét theo mục 2.2. |
| CP đã xếp hàng hoặc gửi lệnh tạo O1 | CP chờ kết quả cuối. Nếu O1 đã tạo booking, chỉ thay thế sau khi hủy thành công. Timeout chưa đủ để kết luận O1 thất bại. |

CP phải bảo đảm chỉ một thao tác thắng giữa thay đơn và gửi lệnh tạo cho đơn cũ. Ví dụ khách đổi ngày từ O1 sang O2 rồi trả nhầm trên tab O1. Khi khách quay về, CP kiểm tra trạng thái O1 và không gửi lệnh tạo cho đơn đã thay thế. PP hoàn đủ khoản O1 chưa dùng theo mục 3.6. Khoản này không khóa O2. Link cũ vẫn có thể nhận tiền theo mục 3.1 nên khách có thể tạm thời bị thu cả hai khoản.

### 3.4. Thông tin hoàn tiền và cập nhật thanh toán

Squad 4 đồng ý gửi số tiền, loại tiền và trạng thái khi có khoản hoàn. Đề xuất dùng `error.details.refund` khi từ chối tạo sau thu tiền và `payload.refund` khi hủy thành công hoặc khi có kết quả đặt phòng dẫn đến hoàn tiền. Nếu chưa có quyết định hoàn tại thời điểm trả lời, PP bỏ `refund` và gửi cập nhật riêng khi có quyết định. Nếu không phát sinh hoàn tiền thì bỏ `refund`. Ví dụ dưới đây là `error.details` khi PP đang hoàn 480 USD cho khách.

```json
{
  "refunded": false,
  "refund": {
    "amount": { "currency": "USD", "value": "480.00" },
    "status": "REFUND_PENDING",
    "version": 2
  }
}
```

`amount` là số tiền cần hoàn theo luật của PP chủ phòng. Với đơn 480 USD, nếu chính sách cho hoàn 50% thì `amount.value` là `"240.00"`. Squad 4 vẫn hoàn đủ khi hủy hợp lệ. `REFUND_PENDING` là đang hoàn, `REFUNDED` là đã xác nhận hoàn khoản tiền đó và `REFUND_FAILED` là lần hoàn bị lỗi. PP chịu trách nhiệm xử lý tiếp. CP không hoàn lần hai.

Trong phản hồi từ chối tạo, giữ `error.details.refunded` để tương thích với mục 2.3. Giá trị này chỉ là `true` khi `refund.status = REFUNDED`. Gửi lại cùng lệnh vẫn nhận kết quả đã lưu.

**Đề xuất một sự kiện chung cho các thay đổi thanh toán.** Vì PP chủ phòng thu tiền, CP cần biết cả khi PP xác nhận đã thu và khi khoản hoàn thay đổi. Squad 4 đề xuất `PartnerPaymentOutcomeChanged` trên topic `pms.reservation.payment.outcome`. Relay chuyển sự kiện đến CP đã xin báo giá. Topic `pms.reservation.outcome` hiện có vẫn báo quyết định về booking.

Đây là nhánh khác với trường hợp hết phòng ở mục 2.3. PP đã tạo booking, sau đó lễ tân từ chối. Hai luồng cập nhật có thể đến CP theo thứ tự khác nhau.

```mermaid
sequenceDiagram
    participant Pay as PP payment-service
    participant PP as PP pms-service
    participant Relay as PMS Relay
    participant CP as CP đối tác
    Pay->>PP: Xác nhận đã thu tiền phiên R1
    PP->>Relay: PartnerPaymentOutcomeChanged · CAPTURED_HELD v1
    Relay->>CP: Đã thu tiền R1
    Note over Relay,CP: Chỉ khi khách về qua successUrl, CP mới gửi lệnh tạo
    CP->>Relay: CreateBooking
    Relay->>PP: Chuyển lệnh tạo
    PP-->>Relay: OK · PENDING_APPROVAL
    Relay-->>CP: OK · PENDING_APPROVAL
    Note over PP,CP: Lễ tân từ chối booking đang chờ duyệt
    par Kết quả booking
        PP->>Relay: pms.reservation.outcome · CANCELLED
        Relay->>CP: Booking đã hủy
    and Thay đổi thanh toán
        Pay->>PP: Bắt đầu hoàn tiền R1
        PP->>Relay: PartnerPaymentOutcomeChanged · REFUND_PENDING v2
        Relay->>CP: Đang hoàn tiền R1
        Pay->>PP: Xác nhận hoàn tiền R1
        PP->>Relay: PartnerPaymentOutcomeChanged · REFUNDED v3
        Relay->>CP: Đã hoàn tiền R1
    end
```

Ví dụ phần `payload` của sự kiện cuối, dùng mã tham chiếu UUID đề xuất ở mục 3.3.

```json
{
  "orderId": "4d1c7e90-3a52-4b86-9f0e-c2a8d5e1b673",
  "paymentSessionId": "740f5cd3-ab95-4e08-a641-40c37d4a7065",
  "version": 3,
  "paymentStatus": "REFUNDED",
  "amount": { "currency": "USD", "value": "480.00" },
  "occurredAt": "2026-12-13T09:20:00Z"
}
```

- `CAPTURED_HELD` báo số tiền PP đã xác minh thu được, kể cả khi chưa có booking. Sự kiện này không kích hoạt lệnh tạo, giữ phòng hay xác nhận booking.
- `REFUND_PENDING`, `REFUNDED` và `REFUND_FAILED` báo số tiền của khoản hoàn. Các bước chi trả cho chủ phòng nằm ngoài phạm vi này.
- PP tăng `version` theo từng phiên khi trạng thái thay đổi. `refund.version` trong phản hồi và `version` của sự kiện dùng chung bộ đếm. CP chỉ áp dụng bản mới hơn cho đúng phiên. Nếu đã nhận v3, CP bỏ qua v2 đến muộn. Hoàn phiên dư R2 không thay đổi booking của R1.

**Nhờ Team 17 xác nhận** Relay có thể chuyển sự kiện mới dựa trên PP và CP của báo giá, `orderId` và `paymentSessionId` kể cả khi chưa có `pmsBookingId` hoặc Relay đã báo `FAILED` không? Khi kết quả booking có trước quyết định hoàn tiền, Team 17 có đồng ý nhận kết quả trước và cập nhật tiền qua sự kiện sau không?

### 3.5. Luật hủy trên báo giá

Squad 4 đề xuất PP chủ phòng trả `payload.cancellationPolicy` dạng chuỗi văn bản trong báo giá thành công. CP hiển thị nguyên văn trước khi khách thanh toán. PP xét yêu cầu hủy theo chính sách của mình. Ví dụ nội dung của Squad 4 như sau.

> Bạn có thể hủy bất kỳ lúc nào khi đặt phòng còn chờ duyệt. Sau khi được xác nhận, bạn chỉ có thể hủy trước giờ nhận phòng theo giờ địa phương của nơi lưu trú. Nếu hủy đúng điều kiện, bạn được hoàn toàn bộ số tiền đã thanh toán.

**Thời điểm xét hủy.** Squad 4 đề xuất bổ sung `payload.requestedAt` (UTC) vào `pms.reservation.cancel.request`. Backend CP ghi nhận lúc nhận yêu cầu hủy của khách. Relay giữ nguyên giá trị này khi chuyển tiếp, gửi lại hoặc đối soát. Nếu Relay tự hủy booking xuất hiện muộn và khách chưa yêu cầu hủy, Relay dùng thời điểm quyết định hủy lần đầu.

Ví dụ, giờ nhận phòng là 14:00 tại chi nhánh. CP nhận yêu cầu lúc 13:59, PP nhận lệnh lúc 14:01. Nếu booking vẫn ở trạng thái `CONFIRMED`, PP chấp nhận hủy vì khách đã yêu cầu trước 14:00. Yêu cầu từ đúng 14:00 trở đi sẽ bị từ chối. `sentAt` chỉ cho biết lúc gửi từng lần nên không dùng để xét hạn hủy.

### 3.6. Lệnh tạo đến sau khi PP đã xử lý khoản thu chưa dùng

Theo mục 3.2, CP chỉ gửi lệnh tạo khi khách quay về qua `successUrl`. Hết hạn báo giá hoặc nhận sự kiện thanh toán không kích hoạt lệnh tạo. Quy tắc dưới đây xử lý lệnh đến muộn hoặc được gửi lại.

PP bắt đầu đối soát khoản thu chưa dùng tại `max(paid_at, expiresAt) + 60 giây`. Mốc này không gia hạn `deadlineAt`. PP giữ nguyên kết quả cuối đã lưu cho cùng lệnh, kể cả khi đã từ chối hoặc đóng khóa. Với đơn chưa có quyết định, bên ghi thành công trước quyết định kết quả.

- Nếu lệnh tạo thắng, PP giữ booking và khoản thanh toán của booking đó.
- Nếu đối soát thắng, PP không giữ phòng và hoàn đủ khoản chưa dùng đúng một lần. Luật hủy ở mục 3.5 chỉ áp dụng khi đã tạo booking.
- Nếu khách trả sau `expiresAt`, giữ `QUOTE_EXPIRED` như tin 12. Nếu khách trả đúng hạn nhưng đối soát thắng, Squad 4 chọn cùng mã và thêm `details.reason = UNUSED_PAYMENT_RECOVERED` cho lệnh khớp đúng đơn, báo giá và phiên.

Ở nhánh đối soát, khách trả lúc 09:14:00 và Q1 hết hạn lúc 09:15:01. PP ghi nhận từ chối lúc 09:16:01, xác nhận hoàn đủ lúc 09:20:00 và nhận lệnh tạo khớp lúc 09:20:02. Ví dụ này giả định chưa có kết quả tạo trước đó và lệnh vẫn trong hạn ghi. Bản nháp trả kết quả sau.

```json
{
  "status": "ERROR",
  "payload": null,
  "error": {
    "code": "QUOTE_EXPIRED",
    "message": "Unused payment claimed by recovery before booking creation.",
    "retryable": false,
    "details": {
      "reason": "UNUSED_PAYMENT_RECOVERED",
      "refunded": true,
      "refund": { "amount": { "currency": "USD", "value": "480.00" }, "status": "REFUNDED", "version": 3 }
    }
  }
}
```

Nếu lần trả lời cuối đầu tiên rơi vào lúc đang hoàn hoặc hoàn lỗi, `refunded` là `false`. PP tiếp tục xử lý và giữ nguyên phản hồi khi nhận lại cùng lệnh. Theo đề xuất 3.4, CP nhận trạng thái mới qua `PartnerPaymentOutcomeChanged`. CP và Relay không hoàn tiền lần hai. Nhờ Team 17 xác nhận việc mở rộng nghĩa của `QUOTE_EXPIRED` so với tin 12.

Với `ROOM_NOT_FOUND`, `CANCELLED` hoặc `DEADLINE_EXPIRED` khi Relay chưa chuyển lệnh tạo tới PP, khoản đã thu nhưng chưa dùng vẫn được xử lý theo mốc trên. Nếu lệnh đã tới PP và phát hiện booking được tạo muộn, Relay gửi hủy. PP áp dụng luật hủy của booking và chỉ hoàn tiền nếu hủy thành công.

### 3.7. Đăng ký địa chỉ quay về

Squad 4 đồng ý chỉ nhận `successUrl` và `cancelUrl` thuộc danh sách mà từng CP đã đăng ký, riêng cho từng môi trường (test, production). PP lưu danh sách trong cấu hình của booking-service.

- PP so khớp phần gốc của địa chỉ, gồm giao thức, tên miền và cổng. Chỉ nhận `https`, không nhận địa chỉ có user info (dạng `https://a@b`), không dùng ký tự đại diện. Khi kiểm tra danh sách đăng ký, PP chỉ xét phần gốc. Khi so hai đích với nhau, PP xét thêm đường dẫn và chuỗi truy vấn theo mục 3.2.
- Mỗi CP chỉ dùng được địa chỉ gốc do chính mình đăng ký. Địa chỉ gốc của CP khác bị từ chối.
- PP kiểm tra cả hai địa chỉ trước khi tạo phiên. Chỉ cần một địa chỉ không khớp, PP trả lỗi đầu vào theo mục 1, không tạo phiên và không cấp link.

Nhờ Team 17 chuyển đề nghị này cho các CP: mỗi CP gửi Squad 4 danh sách địa chỉ gốc cho từng môi trường, một lần cho mỗi môi trường. Khi thêm hoặc đổi địa chỉ, CP báo lại Squad 4.

## 4. Các điểm đã ghi nhận

Squad 4 ghi nhận phần rating và xử lý lệnh rút trước lệnh đăng do Team 17 cập nhật. Hai bên giữ UUID cho `quoteId` và `bookingId`, định tuyến theo `providerId` và dùng `BOOKING_NOT_FOUND` kèm `details.keyClosed = true` khi hủy sau từ chối tạo dứt điểm mà chưa có booking. Squad 4 chờ thông tin Machine 5 và lịch broker từ Team 17.

Cảm ơn Team 17,

Squad 4
