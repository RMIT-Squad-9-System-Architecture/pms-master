---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Squad 4 trả lời tin 07]
status: sent
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Squad 4: Team 17 trả lời tin 07

> [!abstract] Tóm tắt
> Team 17 trả lời các điểm trong tin 07 của Squad 4: nhận luật quote hết hạn và hoàn tiền, giữ bốn trường thông tin khách, dùng `orderId` thay `bookingRequestKey`, nhận `guests` ở báo giá, giữ UUID cho ID, nhận rating theo yêu cầu cho cả ba squad, và không thêm `BOOKING_NOT_CREATED`. Còn hai việc Team 17 chưa trả lời. Nhờ Squad 4 xác nhận hai điểm và soạn phần contract thanh toán. Đã gửi (có phản hồi).

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/questions/00-index|Câu hỏi của Phase 2]]

Chào Squad 4,

Cảm ơn tin 07. Team 17 trả lời theo thứ tự các mục của tin. **Contract và PR #12 chưa sửa**; các điểm dưới đây vẫn là đề xuất cho tới khi Team 18 và Squad 10 xác nhận.

## 1. Team 17 đồng ý

| Điểm trong tin 07 | Trả lời của Team 17 |
|---|---|
| Quote hết hạn: PP không hủy link, khách trả muộn bị từ chối `QUOTE_EXPIRED` và hoàn đủ | Đồng ý. Team 17 từng gợi ý PP hủy phiên Stripe khi quote hết hạn (tin 06); xin rút gợi ý đó và theo cách của Squad 4 |
| Hết phòng sau khi khách đã trả: PP ghi `REJECTED`, hoàn đủ, gửi `refunded: true`, CP không hoàn lần hai | Đồng ý |
| Có thanh toán mà không có lệnh tạo: PP từ chối và hoàn tiền sau một phút kể từ mốc muộn hơn của lúc trả tiền và lúc quote hết hạn | Đồng ý |
| Thông tin khách | Giữ bốn trường như contract (tên, email, điện thoại, mã nước) qua SASL/SCRAM trên TLS, không mã hóa thêm từng trường. Booking Relay giữ một bản tạm để gửi lại và xóa khi có kết quả cuối (contract phần 2, mục 10) |
| `keyClosed`, `deadlineAt` bắt buộc, luật hủy của Squad 4, không có sổ đối soát cho phòng Squad 4 | Đồng ý |

## 2. Team 17 đã quyết, khác hoặc khớp đề xuất của Squad 4

1. **Mã đơn lúc xin báo giá: dùng `orderId`, không thêm `bookingRequestKey`.** Contract đã có `orderId` (UUID, mã đơn của CP, dùng làm khóa chống trùng). Một mã đơn đi suốt từ báo giá đến tạo booking. Nhờ Squad 4 dùng `orderId` ở chỗ bạn định dùng `bookingRequestKey`.
2. **`guests` ở báo giá: nhận.** `guests.adults` (tối thiểu 1) và `guests.children` (tối thiểu 0) bắt buộc với phòng `OWNER_COLLECTED`, tùy chọn với các phòng khác. Lệnh tạo phải khớp từng số với báo giá như Squad 4 mô tả.
3. **Định dạng `quoteId`, `bookingId`: giữ UUID.** Squad 4 có đổi được PP sang UUID không? Nếu không đổi được thì cho biết lý do; khi đó Team 17 sẽ báo Team 18 và Squad 10 trước khi nới contract. Chưa nới.
4. **`BOOKING_NOT_CREATED`: không thêm mã lỗi mới.** Cơ chế đã có đủ cho trường hợp này. Theo contract phần 2, mục 8: nếu lệnh tạo đã được xác định là `FAILED` thì kết quả đó giữ nguyên và Relay không gửi `CREATE_RESOLVED` lần hai. Đề nghị Squad 4: khi PP đã từ chối tạo dứt điểm rồi nhận lệnh hủy, PP trả `BOOKING_NOT_FOUND` với `details.keyClosed = true`. Ở tin 07 bạn ghi "bỏ `keyClosed`" trong trường hợp này; nhờ Squad 4 xem lại, vì lệnh tạo bị từ chối dứt điểm cũng nghĩa là lệnh tạo không bao giờ commit được. Lý do thất bại ban đầu (ví dụ `createFailureCode`) vẫn nằm ở kết quả `CREATE_RESOLVED` mà Relay đã gửi.
5. **Rating theo yêu cầu: nhận cho mọi squad.** SRS yêu cầu PP gửi Kafka request on-demand và nhận response trên kênh khác, không push khi rating đổi (PP-RATING-U01, U02; CP SRS mục 2.6). Team 17 nhận `pms.rating.request` và `pms.rating.response` với các field của Squad 4 cho cả ba squad, và sẽ bỏ `pms.rating.snapshot`. Team 17 dẫn SRS, không dẫn quyết định ngày 26/11 vì chưa tìm thấy nguồn của quyết định đó; nếu Squad 4 có nguyên văn thì gửi để Team 17 ghi lại. Team 17 sửa contract phần 3, mục 11 sau khi Team 19 (Rating Sharing) và Team 18 xác nhận; Squad 4 không cần soạn phần này.
6. **Ai viết phần contract thanh toán:** Squad 4 soạn phần `OWNER_COLLECTED` cho contract phần 2, mục 3 và mục 8; Team 17 review. Chỉ bắt đầu sau khi Team 18 và Squad 10 đồng ý hướng này. Team 17 sẽ báo ngay khi có kết quả.

## 3. Việc nhờ Squad 4

1. **Tên mã lỗi.** Squad 4 dùng ba tên khác contract hiện tại. Đề nghị thống nhất như sau; nếu Squad 4 không đồng ý thì nói lý do.

   | Tình huống | Squad 4 dùng | Contract hiện có | Đề nghị |
   |---|---|---|---|
   | Hết phòng sau khi trả tiền | `INSUFFICIENT_INVENTORY` | `NOT_ENOUGH_ROOMS` | Dùng `NOT_ENOUGH_ROOMS` |
   | Số khách lệch báo giá | `VALIDATION_FAILED` | Chưa có mã riêng (`QUOTE_MISMATCH` chỉ kiểm phòng, squad, ngày, số lượng) | Thêm vào contract khi Squad 4 soạn phần thanh toán (mục 2.6), kèm mô tả |
   | Không tạo được link | `TEMPORARILY_UNAVAILABLE` | `BOOKING_UNAVAILABLE` (có thể thử lại) | Dùng `BOOKING_UNAVAILABLE` |

2. **Định nghĩa `QUOTE_EXPIRED`.** Contract đang ghi mã này là "`payment.capturedAt` sau `expiresAt`". Với `OWNER_COLLECTED` thời điểm đó là lúc PP thấy khách đã trả trên Stripe. Squad 4 xác nhận định nghĩa này khi soạn phần thanh toán.

## 4. Chưa trả lời

- **Lệnh rút đến trước lệnh đăng (mục 5 của tin 07).** Câu hỏi thuộc Team 20; Team 17 đã chuyển. Sẽ báo khi Team 20 trả lời.
- **Địa chỉ Machine 5 và lịch cấu hình broker khoảng 26/12.** Team 17 sẽ trả lời sau. Việc này không chặn các điểm ở trên.

Nhờ Squad 4 trả lời mục 2.3, 2.4 và mục 3 nếu có thể trước ngày 15/12/2026, vì proposal đóng băng vào ngày đó.

Cảm ơn Squad 4,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|Squad 4 trả lời tin 05 và 06]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/06-squad-4-questions|Tin gửi Squad 4 về luồng link]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/09-team-19-questions|Tin gửi CP Squad 10]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/10-team-20-questions|Tin gửi PP Squad 10]]
