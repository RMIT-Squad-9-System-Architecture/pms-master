---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-09
team: squad-4
pic: "Khong Quoc Khanh, Le Nguyen Khuong Duy"
status: ⚪
depends: [BR-08, BR-02]
due: "01/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-09 Payment khi tạo booking (PMS-API-07, 13)

> [!abstract] Mục tiêu
> Create chỉ đi tiếp khi đúng đơn, đúng quote, đúng phiên trả tiền, và lỗi thanh toán về CP đúng mã.

**Điều hướng:** ⬆ [Squad 4](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Khong Quoc Khanh, Le Nguyen Khuong Duy | 01/01 | [BR-08](../phase-1/BR-08-payment-quote.md), [BR-02](../../team-17/phase-2/BR-02-create-relay.md) |

## Đọc

P4 §4, §9; P3 §8; P2 §4.3, §7, §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. `payment` của create chỉ có `mode` (`OWNER_COLLECTED`) và `paymentSessionId`; sai thì `INVALID_REQUEST`.
2. Kiểm (`requestingSquadCode`, `orderId`, `quoteId`, `paymentSessionId`) khớp routing record trước khi trả kết quả đã lưu; lệch thì `QUOTE_MISMATCH` không kèm dữ liệu booking, kết quả đã lưu giữ nguyên.
3. Chuyển đúng `QUOTE_EXPIRED`, `QUOTE_SUPERSEDED`, `PAYMENT_NOT_COMPLETED`, `PAYMENT_AMOUNT_MISMATCH` cùng `details.reason`, `details.keyClosed`, `details.refunded`.
4. Đổi `refund` trong lời từ chối thành `funds`.

## Definition of Done

**Riêng card này**

- [ ] Message create tới chủ phòng không có `capturedAt`, `status`, `amount`, `collectedBySquadCode`, `gateway`, `reference`, `payoutReceiver`.
- [ ] Create mang `paymentSessionId` của đơn khác nhận `QUOTE_MISMATCH`, không lộ booking, kết quả gốc không đổi.
- [ ] Bốn mã lỗi thanh toán đều có test.
- [ ] Từ chối kèm `refund` `REFUND_PENDING` ra `funds` `OWNER_REFUND` / `PENDING` có `version`.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Broker Squad 4 không có topic `pms.booking.*`: test với broker `SQUAD-9`, `SQUAD-10` local.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
