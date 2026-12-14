---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin nhắn gửi Squad 4 về PMS]
status: draft
created: 2026-12-11
---
# Gửi Squad 4: tham gia PMS chung

> [!abstract] Tóm tắt
> Squad 9 đề xuất Squad 4 tham gia PMS chỉ với Provider Portal, để khách của Squad 9 và Squad 10 tìm và đặt được phòng của Squad 4. Tin này nêu những chỗ đề xuất khác với câu trả lời của Squad 4, việc Squad 4 cần làm và những câu cần trả lời. Mong nhận phản hồi **trước ngày 13/12/2026**; mốc chốt đề xuất là 15/12/2026.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-1-squad-4-joins-pms/questions/00-index|Câu hỏi của Phase 1]]

Chào Squad 4,

Cảm ơn các bạn đã trả lời bộ câu hỏi về PMS. Squad 9 đã đối chiếu và viết đề xuất vào contract PMS. Team 18 của Squad 9 đã review, Squad 10 đang được mời review. **Mọi điểm dưới đây vẫn là đề xuất** cho tới khi Squad 10 và Squad 4 xác nhận.

Một điều cần biết trước: trong Project Discussion thread 18 (8/12), thầy trả lời rằng PMS phải làm cùng squad khác và mock không được tính cho PMS ("Mock system is a Simplex integration requirement applied to other Simplex to Ultimo features, not the PMS."). Vì vậy hai bên cần tích hợp thật.

**Tài liệu đầy đủ:** [PR #12 của pms-master](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/12). Đọc mục 13 của PMS plan và contract phần 3 (Provider Portal); phần 2 giải thích luồng đặt phòng. Nếu không mở được repo, báo Squad 9 để nhận file.

## 1. Phạm vi của Squad 4

| Squad 4 làm | Squad 4 không làm |
|---|---|
| Đăng và rút phòng chia sẻ | Không xây module nào của PMS |
| Nhận và xử lý báo giá, đặt phòng, hủy phòng của khách squad khác | Không nối Customer Portal vào PMS |
| Gửi quyết định duyệt hoặc hủy của lễ tân | Không gửi tìm kiếm hay đặt phòng của khách mình qua PMS |
| Nhận điểm đánh giá của khách squad khác | |

Phần này khớp với đề xuất của các bạn là chỉ làm phía khách sạn.

## 2. Những chỗ khác với đề xuất của Squad 4

| Chủ đề | Squad 4 đề xuất | Squad 9 đề xuất | Lý do |
|---|---|---|---|
| Thanh toán | PP Squad 4 tạo link thanh toán | **Theo đề xuất của Squad 4, đã thống nhất 12/12.** PP Squad 4 tạo link Stripe, tự kiểm với Stripe là khách đã trả rồi mới giữ phòng, và hoàn tiền khi từ chối hoặc hủy. Lệnh tạo dùng `payment.mode` mới (ví dụ `OWNER_COLLECTED`) | Tiền vào thẳng Stripe của Squad 4, không cần chuyển tiền giữa các squad |
| Quote hết hạn | So thời điểm PP xử lý với hạn quote | Link Stripe sống tối thiểu 30 phút và PP không hủy link khi quote hết hạn. Khách trả sau `expiresAt` thì PP từ chối `QUOTE_EXPIRED` và hoàn đủ tiền; khách trả đúng hạn vẫn đặt được | Khách trả đúng hạn được đặt, trả muộn được hoàn tiền |
| Hủy phòng | Theo luật của PP | Theo luật của Squad 4 (xin xác nhận) | Bên giữ tiền là bên hoàn tiền |
| Đơn không rõ kết quả | Truy vấn chỉ đọc theo `pmsBookingId` | Dùng `deadlineAt` và ghi lệnh hủy đến trước | Truy vấn không thấy booking vẫn không chặn được lệnh tạo đang chạy |
| `deadlineAt` | Không dùng | **Bắt buộc** | Đây là thứ chặn booking được tạo muộn, thay cho hạn quote |
| Envelope | Giữ envelope hiện có, PMS viết adapter | Dùng envelope và message của contract PMS | Một định dạng chung cho mọi squad |
| TLS và SASL/SCRAM | Chưa có kế hoạch | **Bắt buộc** | Nếu không, mật khẩu đi qua mạng không mã hóa |
| Ngày sinh, quốc tịch, địa chỉ | Muốn nhận trong booking | Không gửi; Squad 4 thu lúc check-in và để tùy chọn | PMS chỉ chuyển tên, email, điện thoại, mã nước, số khách và ngày ở |

**Tiền của khách sạn Squad 4:** tiền vào thẳng Stripe của Squad 4 qua link thanh toán, nên PMS không giữ sổ đối soát cho phòng của Squad 4. Sổ `DUE` / `NOT_DUE` chỉ còn cho booking giữa Squad 9 và Squad 10.

## 3. Việc Squad 4 cần làm

### 3.1. Broker

- [ ] Bật SASL/SCRAM qua TLS.
- [ ] Tạo tài khoản riêng cho PMS, ACL chỉ cho topic `pms.*`, chỉ nhận từ địa chỉ Machine 5.
- [ ] Gửi Squad 9 địa chỉ, port và CA của broker; Squad 9 gửi lại địa chỉ Machine 5.
- [ ] Đồng bộ đồng hồ máy chủ bằng NTP.

### 3.2. Message và topic

Metadata nằm trong body JSON (không phải Kafka header): `messageId`, `correlationId` (UUID), `type`, `version`, `source` (`PP`), `squadCode` (`SQUAD-4`), `replyTo`, `attempt`, `sentAt`, `payload`. Response có thêm `status` và `error` (`code`, `message`, `retryable`, `details`). Riêng yêu cầu tạo booking có thêm `deadlineAt`.

| PP Squad 4 | Topic | Ai tạo topic |
|---|---|---|
| Gửi | `pms.listing.publish.request`, `pms.listing.withdraw.request`, `pms.reservation.quote.response`, `pms.reservation.create.response`, `pms.reservation.cancel.response`, `pms.reservation.outcome` | PMS |
| Nhận | `pms.listing.publish.response`, `pms.listing.withdraw.response`, `pms.reservation.quote.request`, `pms.reservation.create.request`, `pms.reservation.cancel.request`, `pms.rating.snapshot` | PP Squad 4 |

Mỗi topic có 3 partition.

### 3.3. Dữ liệu phòng

- `cityCode` có tiền tố nước (`FR-PAR`, không phải `PAR`); field múi giờ là `timeZone`.
- Tiền là USD dạng `{"currency": "USD", "value": "120.00"}`, không phải số cent.
- `listingVersion` tăng mỗi khi phòng, chi nhánh, hồ sơ provider hoặc gói thay đổi, như các bạn đã nhận làm.
- `imageUrls`: 1 đến 10 URL `https://` công khai, không hết hạn, ảnh đầu là ảnh bìa.
- `subscriptionValidTo` là **ngày cuối còn hiệu lực**; gói kết thúc lúc 00:00 ngày hôm sau theo múi giờ chi nhánh. Đây là câu trả lời cho điểm các bạn hỏi về `period_end`.
- `publicContact.website` được để `null`.

### 3.4. Đặt phòng

- Báo giá: tối đa 30 đêm, `quantity` 1 đến 20, hiệu lực 15 phút, không giữ phòng, giá gốc không giảm. PP **lưu quote** để dùng khi tạo booking. Contract không gửi `membershipTier`. Yêu cầu báo giá kèm URL để khách quay về; câu trả lời kèm link thanh toán Stripe.
- Tạo booking: chống trùng theo `pmsBookingId` (mỗi giá trị tối đa một booking). Mã này do PMS tạo nên không cần khóa ghép với mã squad. Lệnh tạo mang `payment.mode` mới (ví dụ `OWNER_COLLECTED`) và mã phiên thanh toán Stripe để PP kiểm là khách đã trả trước khi giữ phòng; tên field cuối do Squad 4 đề xuất.
- Trả lời trong khoảng 2 giây; PMS đợi 3 giây rồi gửi lại một lần.
- Không tạo gì sau `deadlineAt` cộng 5 giây.
- Nếu lệnh hủy đến trước lệnh tạo: ghi lại là đã hủy rồi mới trả lời, để lệnh tạo đến sau không tạo booking.
- Khi chưa rõ kết quả, PMS gửi lại cùng `pmsBookingId` mỗi phút trong 30 phút, sau đó khoảng 10 phút một lần.

### 3.5. Quyết định của lễ tân và đánh giá

- Gửi `pms.reservation.outcome` với `status` là `CONFIRMED` (duyệt) hoặc `CANCELLED` (từ chối hoặc hủy), qua outbox, gửi tới khi broker nhận.
- Nhận `pms.rating.snapshot`: một bản tóm tắt cho mỗi provider và mỗi squad đối tác. Phần này còn tạm, chờ contract Ratings.
- Trên Squad 9 và 10, điểm của khách sạn Squad 4 gộp từ đánh giá của khách hai squad đó; đánh giá của khách CP Squad 4 không hiển thị ở đó.

## 4. Những câu cần Squad 4 trả lời

1. Các bạn đồng ý hay không với từng dòng ở mục 2? Nếu không, vướng cụ thể ở đâu?

   **Squad 4 trả lời (ghi lại 2026-12-12):** Với dòng *Thanh toán* của mục 2, Squad 4 và Team 17 đã thống nhất ngoài đời là **dùng luồng link thanh toán của Squad 4**, không dùng `PARTNER_COLLECTED`. Các dòng khác của mục 2 chưa có trả lời.

   Luồng đã thống nhất, cho phòng của Squad 4:

   1. CP Squad 9 xin quote, gửi kèm URL để khách quay về.
   2. PP Squad 4 trả giá kèm link Stripe.
   3. Khách trả trên link rồi quay về CP Squad 9.
   4. CP gửi tạo booking với `payment.mode` mới, ví dụ `OWNER_COLLECTED`.
   5. PP Squad 4 tự kiểm với Stripe là đã trả rồi mới giữ phòng.
   6. Từ chối hoặc hủy thì Squad 4 hoàn tiền.

   Chưa qua Team 18 và Squad 10. Ngày 2026-12-12, mục 2 (dòng *Thanh toán*, *Quote hết hạn*, *Hủy phòng*, đoạn sổ đối soát) và mục 3.4 của tin này đã được sửa theo luồng link. Bản Squad 4 nhận ban đầu ghi `PARTNER_COLLECTED` và "Không có `paymentIntentId`".

2. Khi lệnh hủy đến trước lệnh tạo và đã được ghi lại, các bạn gửi được `details.keyClosed: true` trong câu trả lời không? Có thì khách hủy đơn chưa rõ kết quả sẽ được hoàn tiền. Không làm được cũng chấp nhận.
3. Khi nào broker bật xong TLS, SASL/SCRAM và ACL? Next sprint, hạn chót ngày 18/12
4. Ai phụ trách tích hợp PMS, và khi nào chạy thử được với Machine 5? Duy Le, 
5. Ước tính tải: bao nhiêu provider và phòng chia sẻ, thay đổi thường xuyên cỡ nào? 20 phòng, mostly là read intensive from PMS

Cảm ơn các bạn,
Squad 9

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/answers/03-squad-4-answers|Phản hồi của Squad 4]]
- [[design-rationales/integration-design-rationales/06-pms-squad4-scope-change-rationale|Rationale thay đổi phạm vi PMS vì Squad 4]]
