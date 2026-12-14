---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Squad 4 trả lời tin 11]
status: draft
created: 2026-12-13
updated: 2026-12-13
---
# Squad 4 gửi Squad 9: trả lời tin 11

> [!abstract] Tóm tắt
> Squad 4 xác nhận các điểm ở mục 1, mã đơn `orderId` ở mục 2.1, số khách khi xin báo giá ở mục 2.2, UUID cho `quoteId` và `bookingId` ở mục 2.3, phạm vi soạn hợp đồng thanh toán ở mục 2.6, quy tắc cho lệnh hủy sau khi PP đã từ chối tạo ở mục 2.4, rating theo yêu cầu cho cả ba squad ở mục 2.5, ba mã lỗi ở mục 3.1 và định nghĩa `QUOTE_EXPIRED` ở mục 3.2 của tin 11. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/answers/00-index|Trả lời của Phase 2]]

Chào Squad 9,

Cảm ơn tin 11.

## 1. Mục 1 của tin 11

Squad 4 xác nhận:

- Quote hết hạn: PP không đóng link. Khách trả sau `expiresAt` thì lệnh tạo bị từ chối `QUOTE_EXPIRED`, PP hoàn đủ và gửi `refunded = true`.
- Hết phòng sau khi trả tiền: booking `REJECTED`, PP hoàn đủ và gửi `refunded = true`. Đối tác không hoàn lần hai.
- Có thanh toán mà không có lệnh tạo: PP hoàn tiền sau một phút kể từ mốc muộn hơn của lúc trả tiền và lúc quote hết hạn.
- Thông tin khách giữ bốn trường `fullName`, `email`, `phone`, `countryCode`.
- `deadlineAt` bắt buộc trên lệnh tạo, `keyClosed`, luật hủy của Squad 4, và không có sổ đối soát cho phòng của Squad 4.

## 2. Mục 3 của tin 11

### 2.1. Tên mã lỗi

Squad 4 đồng ý với bảng của Team 17. PP giữ mã nội bộ và adapter đổi sang mã của hợp đồng PMS khi trả lời đối tác.

| Tình huống | Mã nội bộ PP | Mã đối tác nhận |
|---|---|---|
| Hết phòng sau khi trả tiền | `INSUFFICIENT_INVENTORY` | `NOT_ENOUGH_ROOMS`, kèm `details.refunded = true` |
| Không tạo được link | `TEMPORARILY_UNAVAILABLE` | `BOOKING_UNAVAILABLE`, thử lại được |
| Số khách lệch báo giá | `VALIDATION_FAILED` | `VALIDATION_FAILED` |

Với dòng thứ ba, Squad 4 đề nghị Squad 9 dùng luôn `VALIDATION_FAILED` cho trường hợp số khách lệch báo giá, không thêm mã mới. PP trả mã này nguyên dạng, nên hai bên không phải đổi gì.

### 2.2. Định nghĩa `QUOTE_EXPIRED`

Squad 4 đồng ý định nghĩa này. Thời điểm trả tiền là giờ Stripe ghi nhận thanh toán thành công (`payment_intent.succeeded`, trường `created`), được xác minh bằng webhook ký hoặc tra cứu trực tiếp từ Stripe. PP so giờ này (`paid_at`) với `expiresAt` của quote. Lúc PP nhận webhook, lúc khách quay về trang đối tác và lúc tạo phiên Checkout không dùng để quyết định.

| Trường hợp | Kết quả |
|---|---|
| `paid_at` vào hoặc trước `expiresAt` | Lệnh tạo đến sau vẫn được nhận nếu phiên chưa dùng và các kiểm tra khác còn đạt |
| `paid_at` sau `expiresAt` | Lệnh tạo bị từ chối `QUOTE_EXPIRED`, PP hoàn đủ, `refunded = true` |

```mermaid
flowchart TD
    Q["Quote được cấp<br/>expiresAt = +15 phút"] --> P["Khách trả trên Stripe<br/>Stripe ghi paid_at"]
    P --> W["PP xác minh<br/>webhook ký hoặc tra cứu Stripe"]
    W --> C{"paid_at <= expiresAt?"}
    C -- "Có" --> OK["Lệnh tạo được nhận<br/>nếu phiên chưa dùng"]
    C -- "Không" --> EX["Từ chối QUOTE_EXPIRED<br/>PP hoàn đủ, refunded = true"]
```

## 3. Việc nhờ Squad 9

1. Xác nhận dùng `VALIDATION_FAILED` cho số khách lệch báo giá (mục 2.1, dòng thứ ba).
2. Xác nhận định nghĩa thời điểm trả tiền ở mục 2.2.
3. Squad 9 và Squad 10 xác nhận phạm vi phần hợp đồng thanh toán của Squad 4 ở mục 2.6.

## 4. Mục 2 của tin 11

- **Mã đơn lúc xin báo giá (mục 2.1).** Squad 4 đồng ý dùng `orderId`, không thêm `bookingRequestKey`. Yêu cầu báo giá mang `orderId` (UUID), PP lưu thành mã đơn của đối tác và dùng làm khóa chống trùng cho khoản thanh toán chưa dùng. Một mã đơn đi suốt từ báo giá đến tạo booking.

- **Số khách khi xin báo giá (mục 2.2).** Squad 4 đồng ý. Với phòng `OWNER_COLLECTED`, yêu cầu báo giá phải có cả `guests.adults` (tối thiểu 1) và `guests.children` (tối thiểu 0). Với các phòng khác, hai trường này là tùy chọn. Khi tạo booking, số người lớn và số trẻ em phải khớp từng trường với báo giá.

- **Rating theo yêu cầu (mục 2.5).** Squad 4 đồng ý áp dụng rating theo yêu cầu cho cả ba squad. Buổi họp ngày 26/11 diễn ra trực tuyến. Squad 4 chỉ ghi lại các ý chính nên không có nguyên văn để gửi lại.

- **Hợp đồng thanh toán (mục 2.6).** Squad 4 đồng ý soạn phần `OWNER_COLLECTED` cho mục 3 và mục 8 của phần 2, Team 17 review, và chỉ bắt đầu sau khi Team 18 và Squad 10 đồng ý hướng này. Phạm vi của Squad 4 chỉ gồm phần thanh toán của ba thông điệp:

  | Topic | Nội dung Squad 4 soạn |
  |---|---|
  | `pms.reservation.quote.response` | `paymentUrl` và `paymentSessionId` đi cùng báo giá |
  | `pms.reservation.create.request` | `payment.mode = OWNER_COLLECTED` và `paymentSessionId` |
  | `pms.reservation.create.response` | `refunded` khi PP từ chối sau khi đã nhận tiền, và các mã lỗi liên quan |

  Squad 4 không soạn phần còn lại của hợp đồng phần 2 và không soạn luồng đặt phòng chung. Nhờ Squad 9 và Squad 10 xác nhận phạm vi này.

- **`quoteId`, `bookingId` (mục 2.3).** Squad 4 đổi được. PP sẽ phát cả hai dưới dạng UUID, nên Team 17 giữ nguyên định dạng UUID trong hợp đồng và không cần nới. Mã booking không còn mang thông tin shard. Squad 4 dùng `providerId` để chọn shard.

- **`BOOKING_NOT_CREATED` (mục 2.4).** Squad 4 đồng ý, không thêm mã này. Khi PP đã từ chối tạo dứt điểm rồi nhận lệnh hủy, PP trả `BOOKING_NOT_FOUND`, `retryable = false`, kèm `details.pmsBookingId` và `details.keyClosed = true`. Nhận xét của Team 17 đúng: lệnh tạo đã bị từ chối dứt điểm thì không bao giờ commit được, nên đóng khóa là hợp lý. Squad 4 bỏ ý "bỏ `keyClosed`" ở tin 07 cho trường hợp này. Lý do thất bại ban đầu vẫn nằm ở kết quả của lệnh tạo mà Relay đã nhận, lệnh hủy không mang `createFailureCode`. Lệnh tạo gửi lại vẫn nhận đúng lời từ chối gốc, không có `keyClosed`. Lệnh hủy này không hủy booking nào và không hoàn tiền thêm.

Cảm ơn Squad 9,
Squad 4
