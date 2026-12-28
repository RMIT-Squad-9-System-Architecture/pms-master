---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Squad 4"]
---

# 👥 Squad 4: `booking.payment`

> [!abstract] Phạm vi
> Phần thanh toán của Booking Relay: field và luật thanh toán trong PMS-API-06 đến 09, 12 đến 15, và outcome hoàn tiền. Kèm broker Squad 4.

**Điều hướng:** ⬆ [Task Breakdown](../00-index.md) · [Definition of Done](../01-definition-of-done.md)

**PIC của team:** Khong Quoc Khanh, Le Nguyen Khuong Duy.

## 🚦 Ba phase

Mỗi phase một thư mục và một hạn: xong hết card của phase rồi mới sang phase sau.

| Phase | Hạn | Card |
|---|---|---|
| [Phase 1: Nền](phase-1/00-index.md) | Thứ Tư 30/12 | [SEC-4](phase-1/SEC-4-broker-security.md), [BR-08](phase-1/BR-08-payment-quote.md) |
| [Phase 2: Luồng chính](phase-2/00-index.md) | Thứ Sáu 01/01 | [BR-09](phase-2/BR-09-payment-create.md) |
| [Phase 3: Hoàn thiện và chạy thử](phase-3/00-index.md) | Chủ nhật 03/01 | [BR-10](phase-3/BR-10-payment-cancel.md), [BR-06](phase-3/BR-06-refund-outcome.md) |

## Lưu ý

- Chỉ sửa `booking.payment` và migration của nó.
- Không có Customer Portal trong PMS nên broker Squad 4 không có `pms.search.*`, `pms.booking.*`.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
