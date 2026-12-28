---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-06
team: squad-4
pic: "Khong Quoc Khanh, Le Nguyen Khuong Duy"
status: ⚪
depends: [BR-03, BR-05]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-06 Chuyển trạng thái hoàn tiền (FUNDS_UPDATED)

> [!abstract] Mục tiêu
> Squad đặt biết tiền đã hoàn hay hoàn lỗi, và create treo được kết thúc khi tiền đã trả lại.

**Điều hướng:** ⬆ [Squad 4](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Khong Quoc Khanh, Le Nguyen Khuong Duy | 03/01 | [BR-03](../../team-17/phase-2/BR-03-reconcile-create-resolved.md), [BR-05](../../team-17/phase-2/BR-05-receptionist-decision.md) |

## Đọc

P4 §5, §6; P2 §9

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Đọc `pms.reservation.payment.outcome` (key `orderId`), chỉ nhận từ squad đã cấp quote cho (`requestingSquadCode`, `orderId`).
2. Lưu theo (`requestingSquadCode`, `orderId`) kèm `version`, kể cả khi chưa đọc create nào.
3. Publish `FUNDS_UPDATED` (`PENDING`, `SUCCEEDED`, `FAILED`), giữ nguyên `version`.
4. Chỉ `UNUSED_PAYMENT_RECOVERED` + `REFUNDED` mới kết thúc create treo: thêm `CREATE_RESOLVED` `FAILED` / `NOT_CREATED` với `outcomeId` riêng.
5. Cùng `version` mà nội dung khác: giữ bản đầu, ghi log cho người vận hành.
6. Cho BR-07 phát lại các message hoàn tiền đã lưu, giữ đúng `outcomeId` và `version`.

## Definition of Done

**Riêng card này**

- [ ] Nhánh A của P2 §9: hai `FUNDS_UPDATED` và một `CREATE_RESOLVED`.
- [ ] Nhánh B (đơn đã `CANCELLED`): không có `CREATE_RESOLVED`.
- [ ] `REFUND_PENDING`, `REFUND_FAILED` không kết thúc create.
- [ ] Message từ squad khác bị bỏ, có log.
- [ ] Phát lại một message hoàn tiền ra đúng `outcomeId` và `version` cũ.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Code trong sub-package `booking.payment`. Routing record và `CREATE_RESOLVED` dùng phần của Team 17 (BR-01, BR-03, BR-05).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
