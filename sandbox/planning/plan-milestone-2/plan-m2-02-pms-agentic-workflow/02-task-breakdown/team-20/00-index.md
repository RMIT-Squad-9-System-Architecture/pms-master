---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 20"]
---

# 👥 Team 20: `listing`

> [!abstract] Phạm vi
> Listing Publication: đăng, gỡ phòng và xử lý gói hết hạn (PMS-API-10, 11). Kèm broker Squad 10.

**Điều hướng:** ⬆ [Task Breakdown](../00-index.md) · [Definition of Done](../01-definition-of-done.md)

**PIC của team:** Nguyen Phu Minh Quang.

## 🚦 Ba phase

Mỗi phase một hạn, xong hết card của phase rồi mới sang phase sau. Trong phase, làm theo số thứ tự. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

### Phase 1: Nền, hạn Thứ Tư 30/12

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [NET-10](NET-10-broker-access.md) | Cho PMS vào broker của Squad 10 | Không | ⚪ Chưa làm |
| 2 | [LP-01](LP-01-publish.md) | Nhận đăng và cập nhật phòng (PMS-API-10) | Không | ⚪ Chưa làm |

### Phase 2: Luồng chính, hạn Thứ Sáu 01/01

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [LP-02](LP-02-withdraw.md) | Gỡ phòng, kể cả khi lệnh gỡ đến trước (PMS-API-11) | [LP-01](LP-01-publish.md) | ⚪ Chưa làm |
| 2 | [LP-03](LP-03-subscription-end.md) | Gỡ phòng khi gói hết hạn và đăng lại khi gia hạn | [LP-01](LP-01-publish.md) | ⚪ Chưa làm |

### Phase 3: Hoàn thiện và chạy thử, hạn Chủ nhật 03/01

Không có card mới: ghép với portal, chạy thử từ đầu đến cuối, sửa lỗi, rồi đóng băng.

## Lưu ý

- Search, Booking và Rating đọc phòng từ dữ liệu của team qua view, nên các team khác chờ dữ liệu này.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
