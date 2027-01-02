---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-02
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [BR-01]
due: "01/01"
created: 2026-12-27
updated: 2027-01-01
---
# 🧩 BR-02 Chuyển tạo booking (PMS-API-07, 13)

> [!abstract] Mục tiêu
> Một đơn chỉ ra tối đa một booking, kể cả khi mạng lỗi hay gửi lại.

**Điều hướng:** ⬆ [Team 17](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Tran Nhat Minh | 01/01 | [BR-01](../phase-1/BR-01-quote-relay.md) |

## Đọc

P2 §3, §4.3, §7; P3 §8

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc create; khóa theo (`squadCode`, `orderId`); đơn đã xử lý thì trả kết quả đã lưu, sau khi `booking.payment` kiểm khớp đơn (BR-09).
2. Kiểm gói còn hạn lúc đọc attempt đầu trong cửa sổ 10 giây; `quoteId` không biết thì `QUOTE_NOT_FOUND`.
3. Chuyển cho chủ phòng: `pmsBookingId` làm key, `deadlineAt` = `sentAt` + 30 giây, `requestingSquadCode`, `guest` (4 field), `adults`, `children`, `payment` lấy từ `booking.payment` (BR-09).
4. Chờ 3 giây, gửi lại sau 1 giây; trong 7 giây trả `CREATED` kèm booking, hoặc `OUTCOME_UNKNOWN` (status `OK`, không có `error`).
5. Lời từ chối đọc được sau khi đã gửi lại chỉ là kết quả cuối khi có `details.keyClosed` `true`.
6. Attempt 4 đã quá cửa sổ mà chưa chuyển lần nào thì kết thúc `DEADLINE_EXPIRED`.
7. Giữ thông tin khách chỉ khi còn có thể phải gửi lại; xóa khi có kết quả cuối.

## Definition of Done

**Riêng card này**

- [ ] Gửi lại cùng `orderId`: cùng kết quả; chủ phòng nhận cùng `pmsBookingId` và `deadlineAt`.
- [ ] Chủ phòng im lặng: `OUTCOME_UNKNOWN` trong 7 giây, không có `error`.
- [ ] Từ chối không có `keyClosed` sau khi gửi lại: vẫn `OUTCOME_UNKNOWN`.
- [ ] `NOT_ENOUGH_ROOMS` ở lần đọc đầu: response lỗi, `details` có `orderId` và `pmsBookingId`.
- [ ] Sau kết quả cuối, cột thông tin khách rỗng.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng.

Cả hai câu đã chốt ngày 01/01 (Tran Nhat Minh).

1. **PMS tự từ chối create của một đơn đã có quote** (`quoteId` khác, phòng của squad khác, phòng không được chia sẻ, thiếu field): đó có phải kết quả cuối của đơn không? P2 §7 nói mọi create kết thúc bằng một `CREATE_RESOLVED`, kể cả khi Booking Relay từ chối; P4 §4 (phía chủ phòng) nói request không khớp đơn thì không đóng gì.
   - **Chốt: có.** PMS ghi đơn là `FAILED` kèm mã từ chối của create đầu tiên, kể cả khi create không khớp đơn, để BR-03 gửi được `CREATE_RESOLVED`. P4 §4 chỉ giữ nguyên đơn khi đơn đã có kết quả hoặc có create đang chạy. Code: [pms-service #28](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/28), thay cách "không lưu" chọn ngày 31/12.
   - **Hệ quả:** create đúng gửi sau đó của cùng đơn nhận lại lời từ chối đã lưu. BR-09 và BR-03 lưu ý: gửi lại một create không khớp đơn sẽ nhận `QUOTE_MISMATCH`, còn `CREATE_RESOLVED` mang mã đã lưu.
2. **Chủ phòng không còn kết nối ở attempt 4** (attempt vẫn trong 10 s): BR-02 ghi `FAILED` / `DEADLINE_EXPIRED`, trong khi P2 §7 chỉ nói mã này cho attempt 4 đã quá cửa sổ.
   - **Chốt: giữ nguyên code.** Không còn attempt nào sau attempt 4 và create chưa từng được chuyển. Không ghi thì đơn treo không có kết quả và BR-03 không có gì để gửi.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
