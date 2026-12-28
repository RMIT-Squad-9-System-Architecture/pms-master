---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-10
team: squad-4
pic: "Khong Quoc Khanh, Le Nguyen Khuong Duy"
status: ⚪
depends: [BR-08, BR-04, BR-05]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-10 Payment khi hủy và khi lễ tân quyết định (PMS-API-08, 14, 15)

> [!abstract] Mục tiêu
> Hủy phòng đi đúng luật hoàn tiền của part 4, và khách thấy được tiền hoàn.

**Điều hướng:** ⬆ [Squad 4](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Khong Quoc Khanh, Le Nguyen Khuong Duy | 03/01 | [BR-08](../phase-1/BR-08-payment-quote.md), [BR-04](../../team-17/phase-2/BR-04-cancel-relay.md), [BR-05](../../team-17/phase-2/BR-05-receptionist-decision.md) |

## Đọc

P4 §7; P3 §9, §10; P2 §8, §9

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. `requestedAt` muộn hơn giờ đọc quá 5 giây thì `INVALID_REQUEST`; giữ nguyên giá trị khi gửi lại và đối soát.
2. Chuyển cancel kèm `requestingSquadCode`, `orderId`; đặt `createUnresolved` `true` khi create chưa có kết quả, không gửi field này cho `SQUAD-4`.
3. Chuyển đúng `CANCELLATION_NOT_ALLOWED` và `details.denyReason` (`PAST_CHECKIN`, `INVALID_STATUS`).
4. Đổi `refund` thành `funds` (`OWNER_REFUND` kèm `version`, hoặc `NONE` khi `refund` null) cho response hủy, `BOOKING_CANCELLED` và quyết định của lễ tân.

## Definition of Done

**Riêng card này**

- [ ] `requestedAt` muộn quá 5 giây bị từ chối.
- [ ] Khi create còn treo, chủ phòng `SQUAD-10` nhận `createUnresolved`, `SQUAD-4` không nhận.
- [ ] `refund` `REFUND_PENDING`, `REFUNDED`, `REFUND_FAILED` ra `funds` `PENDING`, `SUCCEEDED`, `FAILED` kèm `version`; `refund` null ra `NONE` / `NOT_APPLICABLE`.
- [ ] Lễ tân hủy kèm hoàn tiền: `funds` `PENDING` có `version`.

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
