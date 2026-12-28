---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 19"]
---

# 👥 Team 19: `rating`

> [!abstract] Phạm vi
> Rating Sharing: bản sao điểm và chuyển review giữa các platform (PMS-API-16 đến 20).

**Điều hướng:** ⬆ [Task Breakdown](../00-index.md) · [Definition of Done](../01-definition-of-done.md)

**PIC của team:** Vinh Le.

## 🚦 Ba phase

Mỗi phase một hạn, xong hết card của phase rồi mới sang phase sau. Trong phase, làm theo số thứ tự. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

### Phase 1: Nền, hạn Thứ Tư 30/12

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [RS-01](RS-01-summary-copy.md) | Bản sao điểm rating và cách gộp (PMS-API-17) | Không | ⚪ Chưa làm |

### Phase 2: Luồng chính, hạn Thứ Sáu 01/01

| # | Card | Việc | Cần trước | Trạng thái |
|---|---|---|---|---|
| 1 | [RS-02](RS-02-review-relay.md) | Chuyển review giữa hai platform (PMS-API-18, 20) | [RS-01](RS-01-summary-copy.md) | ⚪ Chưa làm |
| 2 | [RS-03](RS-03-partner-summaries.md) | Trả điểm cho CP và PP (PMS-API-16, 19) | [RS-01](RS-01-summary-copy.md) | ⚪ Chưa làm |

### Phase 3: Hoàn thiện và chạy thử, hạn Chủ nhật 03/01

Không có card mới: ghép với portal, chạy thử từ đầu đến cuối, sửa lỗi, rồi đóng băng.

## Lưu ý

- Handler `partner-reviews` trả `Deduplication.NONE` để PMS không lưu nội dung review.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
