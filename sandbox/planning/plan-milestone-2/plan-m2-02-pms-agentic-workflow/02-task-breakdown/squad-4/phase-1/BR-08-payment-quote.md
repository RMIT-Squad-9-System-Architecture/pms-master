---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-08
team: squad-4
pic: "Khong Quoc Khanh, Le Nguyen Khuong Duy"
status: ⚪
depends: []
due: "30/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-08 Payment trong báo giá (PMS-API-06, 12)

> [!abstract] Mục tiêu
> Khách của squad này nhận được link trả tiền và chính sách hủy của chủ phòng.

**Điều hướng:** ⬆ [Squad 4](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Khong Quoc Khanh, Le Nguyen Khuong Duy | 30/12 | Không |

## Đọc

P4 §2, §3, §9; P3 §7; P2 §6, §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Viết phần báo giá của `booking.payment`; Booking Relay (BR-01) gọi qua interface `PaymentRules`.
2. Chuyển `orderId`, `replacesOrderId`, `guests`, `successUrl`, `cancelUrl` tới chủ phòng.
3. Chuyển `payment.mode`, `paymentUrl`, `paymentSessionId`, `cancellationPolicy`, `expiresAt` về CP.
4. Giữ nguyên `details.reason` (`PREVIOUS_SESSION_NOT_CLOSED`, `PREVIOUS_ORDER_PAID`) và mã đi kèm.
5. Không lưu lỗi retryable của báo giá làm kết quả của `correlationId`: mỗi lần gửi lại đều được chuyển và kiểm lại, kể cả sau 4 attempt.
6. Đưa `quoteId`, `paymentSessionId` vào routing record.

## Definition of Done

**Riêng card này**

- [ ] Response báo giá tới CP đủ 5 field thanh toán, khớp fixture.
- [ ] `QUOTE_MISMATCH` kèm `PREVIOUS_ORDER_PAID` tới CP nguyên vẹn.
- [ ] Gửi lại sau `PREVIOUS_SESSION_NOT_CLOSED` được chuyển tiếp tới chủ phòng, không trả lỗi đã lưu.
- [ ] PMS không lưu dữ liệu thẻ, tài khoản PayPal hay mã tham chiếu thanh toán.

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
