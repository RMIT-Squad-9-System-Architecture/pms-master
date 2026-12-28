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

Mỗi phase một thư mục và một hạn: xong hết card của phase rồi mới sang phase sau.

| Phase | Hạn | Card |
|---|---|---|
| [Phase 1: Nền](phase-1/00-index.md) | Thứ Tư 30/12 | [PC-08](phase-1/PC-08-squad9-broker-user.md), [PC-09](phase-1/PC-09-deploy-machine-5.md), [BR-01](phase-1/BR-01-quote-relay.md) |
| [Phase 2: Luồng chính](phase-2/00-index.md) | Thứ Sáu 01/01 | [BR-02](phase-2/BR-02-create-relay.md), [BR-03](phase-2/BR-03-reconcile-create-resolved.md), [BR-04](phase-2/BR-04-cancel-relay.md), [BR-05](phase-2/BR-05-receptionist-decision.md) |
| [Phase 3: Hoàn thiện và chạy thử](phase-3/00-index.md) | Chủ nhật 03/01 | [BR-07](phase-3/BR-07-operator-replay.md) |

## Lưu ý

- Một người làm cả `common` và `booking` (PQ-3503).
- Squad 4 chờ BR-01 đến BR-05 mới làm tiếp được phần thanh toán, nên làm các card này sớm.
- Thanh toán trong booking do Squad 4 code.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
