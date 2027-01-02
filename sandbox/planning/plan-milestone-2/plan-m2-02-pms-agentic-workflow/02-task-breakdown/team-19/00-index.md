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

Mỗi phase một thư mục và một hạn: xong hết card của phase rồi mới sang phase sau.

| Phase | Hạn | Card |
|---|---|---|
| [Phase 1: Nền](phase-1/00-index.md) | Thứ Tư 30/12 | [RS-01](phase-1/RS-01-summary-copy.md) |
| [Phase 2: Luồng chính](phase-2/00-index.md) | Thứ Sáu 01/01 | [RS-02](phase-2/RS-02-review-relay.md), [RS-03](phase-2/RS-03-partner-summaries.md) |
| [Phase 3: Hoàn thiện và chạy thử](phase-3/00-index.md) | Chủ nhật 03/01 | Ghép và chạy thử theo [checklist nghiệm thu](phase-3/01-ratings-acceptance.md) |

## Lưu ý

- Handler `partner-reviews` trả `Deduplication.NONE` để PMS không lưu nội dung review.
- [Theo dõi PR và bằng chứng theo phase](phase-3/01-ratings-acceptance.md); giữ card mở đến khi hoàn thành review và nghiệm thu liên portal.

## 🔗 Liên kết kiến thức
- [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md)
