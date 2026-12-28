---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 17"]
---

# 👥 Team 17: `common`, `booking`

> [!abstract] Phạm vi
> Lõi chung và Booking Relay: chuyển báo giá, đặt, hủy giữa squad đặt và squad chủ phòng (PMS-API-06 đến 09, 12 đến 15). Kèm broker Squad 9 và deploy Máy 5.

**Điều hướng:** ⬆ [Task Breakdown](../00-index.md) · [Definition of Done](../01-definition-of-done.md)

**PIC của team:** Tran Nhat Minh.

## 🚦 Ba phase

Mỗi phase một hạn, xong hết card của phase rồi mới sang phase sau. Trong phase, làm theo số thứ tự. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

### Phase 1: Nền, hạn Thứ Tư 30/12

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [PC-08](PC-08-squad9-broker-user.md) | Cho PMS vào broker của Squad 9 | Không | ⚪ Chưa làm |
| 2 | [PC-09](PC-09-deploy-machine-5.md) | Đưa PMS có nghiệp vụ lên Máy 5 | [PC-08](PC-08-squad9-broker-user.md) | ⚪ Chưa làm |
| 3 | [BR-01](BR-01-quote-relay.md) | Chuyển báo giá (PMS-API-06, 12) | Không | ⚪ Chưa làm |

### Phase 2: Luồng chính, hạn Thứ Sáu 01/01

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [BR-02](BR-02-create-relay.md) | Chuyển tạo booking (PMS-API-07, 13) | [BR-01](BR-01-quote-relay.md) | ⚪ Chưa làm |
| 2 | [BR-03](BR-03-reconcile-create-resolved.md) | Đối soát và CREATE_RESOLVED | [BR-02](BR-02-create-relay.md) | ⚪ Chưa làm |
| 3 | [BR-04](BR-04-cancel-relay.md) | Chuyển hủy (PMS-API-08, 14) | [BR-02](BR-02-create-relay.md) | ⚪ Chưa làm |
| 4 | [BR-05](BR-05-receptionist-decision.md) | Chuyển quyết định của lễ tân (PMS-API-15, 09) | [BR-02](BR-02-create-relay.md) | ⚪ Chưa làm |

### Phase 3: Hoàn thiện và chạy thử, hạn Chủ nhật 03/01

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [BR-07](BR-07-operator-replay.md) | Gửi lại outcome khi squad báo bị mất | [BR-03](BR-03-reconcile-create-resolved.md), ⏳ [BR-06](../squad-4/BR-06-refund-outcome.md) (Squad 4) | ⚪ Chưa làm |

Sau đó ghép với portal, chạy thử từ đầu đến cuối, sửa lỗi, rồi đóng băng.

## Lưu ý

- Một người làm cả `common` và `booking` (PQ-3503).
- Squad 4 chờ BR-01 đến BR-05 mới làm tiếp được phần thanh toán, nên làm các card này sớm.
- Thanh toán trong booking do Squad 4 code.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
