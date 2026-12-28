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

## 🚦 Thứ tự làm

Làm từ trên xuống, bắt đầu bằng card số 1. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract.

| # | Card | Việc | Hạn | Cần trước | Trạng thái |
|---|---|---|---|---|---|
| 1 | [RS-01](RS-01-summary-copy.md) | Bản sao điểm rating và cách gộp (PMS-API-17) | 04/01 | Không | ⚪ Chưa làm |
| 2 | [RS-02](RS-02-review-relay.md) | Chuyển review giữa hai platform (PMS-API-18, 20) | 05/01 | [RS-01](RS-01-summary-copy.md) | ⚪ Chưa làm |
| 3 | [RS-03](RS-03-partner-summaries.md) | Trả điểm cho CP và PP (PMS-API-16, 19) | 05/01 | [RS-01](RS-01-summary-copy.md) | ⚪ Chưa làm |

## Lưu ý

- RS-01 hạn 04/01, nhưng mốc 31/12 cần đã có PR đầu tiên.
- Handler `partner-reviews` trả `Deduplication.NONE` để PMS không lưu nội dung review.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
