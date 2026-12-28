---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, pps]
aliases: [PLAN-PMS-M2-02 Open Questions]
status: Draft
created: 2026-12-27
updated: 2026-12-27
---
# Open Questions

> [!abstract] TL;DR
> Năm câu cần người chốt trước khi áp dụng. PQ-3501 chặn Squad 10, chốt trước tiên.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/05-pending-questions/00-index|Pending Questions]]

| Mã | Câu hỏi | Đề xuất | Người chốt | Hạn | Trạng thái |
|---|---|---|---|---|---|
| PQ-3501 | Cho Squad 10 và Squad 4 vào `pms-service` thế nào? | Gỡ runner và token deploy, rồi cấp write cho một PIC mỗi team. Phương án khác: gửi patch cho Squad 9 (an toàn hơn, chậm, khó chấm đóng góp) | Luong Chi Bach | 28/12 | 🟡 Mở |
| PQ-3503 | Ai trong Team 17 làm `common` và `booking`? | Bách làm `common`, Hải làm `booking` | Team 17 | 28/12 | 🟡 Mở |
| PQ-3504 | Các squad có nhận workflow này, và dùng kênh chung nào? `pms-master` chưa ghi kênh nào | Gửi ở buổi họp squad gần nhất, mở PR vào `pms-master` | Các squad | 29/12 | 🟡 Mở |
| PQ-3505 | Ai là người giữ contract (trả lời câu hỏi agent ghi trong card)? PQ-304 của PLAN-M2-03 còn TBD | Một người Squad 9, trả lời trong 24 giờ | Squad 9 | 28/12 | 🟡 Mở |
| PQ-3506 | Thu và hoàn tiền phía chủ phòng của Team 17 (PP9-01, PP9-02) chưa có trong Sprint 5, 6: ai trong team làm, và nếu không kịp thì cắt gì? | Làm phần thu (PP9-01) trước cho E2E-02, rồi tới hoàn tự động tối thiểu (PP9-02). Hoàn tay không thay được: P4 §6 chỉ cho operator hoàn tay sau khi đã gửi `REFUND_FAILED` | Team 17 | 30/12 | 🟡 Mở |

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/01-workflow|Workflow]]
