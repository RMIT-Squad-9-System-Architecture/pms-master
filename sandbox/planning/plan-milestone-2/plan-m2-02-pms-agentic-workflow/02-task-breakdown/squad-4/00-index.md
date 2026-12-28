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

## 🚦 Thứ tự làm

Làm từ trên xuống, bắt đầu bằng card số 1. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

| #   | Card                              | Việc                                                          | Hạn   | Cần trước                                                                                                                                              | Trạng thái |
| --- | --------------------------------- | ------------------------------------------------------------- | ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------- |
| 1   | [SEC-4](SEC-4-broker-security.md) | Bật TLS, SCRAM và ACL trên broker Squad 4                     | 30/12 | Không                                                                                                                                                  | ⚪ Chưa làm |
| 2   | [BR-08](BR-08-payment-quote.md)   | Payment trong báo giá (PMS-API-06, 12)                        | 30/12 | Không                                                                                                                                                  | ⚪ Chưa làm |
| 3   | [BR-09](BR-09-payment-create.md)  | Payment khi tạo booking (PMS-API-07, 13)                      | 01/01 | [BR-08](BR-08-payment-quote.md), ⏳ [BR-02](../team-17/BR-02-create-relay.md) (Team 17)                                                                 | ⚪ Chưa làm |
| 4   | [BR-10](BR-10-payment-cancel.md)  | Payment khi hủy và khi lễ tân quyết định (PMS-API-08, 14, 15) | 02/01 | [BR-08](BR-08-payment-quote.md), ⏳ [BR-04](../team-17/BR-04-cancel-relay.md) (Team 17), ⏳ [BR-05](../team-17/BR-05-receptionist-decision.md) (Team 17) | ⚪ Chưa làm |
| 5   | [BR-06](BR-06-refund-outcome.md)  | Chuyển trạng thái hoàn tiền (FUNDS_UPDATED)                   | 02/01 | ⏳ [BR-03](../team-17/BR-03-reconcile-create-resolved.md) (Team 17), ⏳ [BR-05](../team-17/BR-05-receptionist-decision.md) (Team 17)                     | ⚪ Chưa làm |

## Lưu ý

- Chỉ sửa `booking.payment` và migration của nó.
- Không có Customer Portal trong PMS nên broker Squad 4 không có `pms.search.*`, `pms.booking.*`.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
