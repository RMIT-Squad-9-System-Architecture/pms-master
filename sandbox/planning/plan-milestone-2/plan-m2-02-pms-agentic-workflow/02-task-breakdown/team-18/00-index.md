---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 18"]
---

# 👥 Team 18: `search`

> [!abstract] Phạm vi
> Listing Search: thành phố, provider và phòng của squad khác (PMS-API-01 đến 05).

**Điều hướng:** ⬆ [Task Breakdown](../00-index.md) · [Definition of Done](../01-definition-of-done.md)

**PIC của team:** Dao Duc Lam.

## 🚦 Thứ tự làm

Làm từ trên xuống, bắt đầu bằng card số 1. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

| # | Card | Việc | Hạn | Cần trước | Trạng thái |
|---|---|---|---|---|---|
| 1 | [LS-01](LS-01-cities.md) | Danh sách thành phố của squad khác (PMS-API-01) | 31/12 | Không | ⚪ Chưa làm |
| 2 | [LS-02](LS-02-providers.md) | Tìm provider và chi tiết provider (PMS-API-02, 03) | 01/01 | [LS-01](LS-01-cities.md) | ⚪ Chưa làm |
| 3 | [LS-03](LS-03-rooms.md) | Danh sách phòng và chi tiết phòng (PMS-API-04, 05) | 02/01 | [LS-01](LS-01-cities.md) | ⚪ Chưa làm |

## Lưu ý

- View `listing.active_listing` đã có, còn trống cho tới khi Team 20 đăng phòng.
- Topic search không có dead-letter.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
