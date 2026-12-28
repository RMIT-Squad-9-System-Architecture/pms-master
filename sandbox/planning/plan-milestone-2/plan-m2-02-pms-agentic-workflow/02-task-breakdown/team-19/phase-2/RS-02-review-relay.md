---
tags: [planning, milestone-2, pms, task-card, pps]
task: RS-02
team: team-19
pic: "Vinh Le"
status: ⚪
depends: [RS-01]
due: "01/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 RS-02 Chuyển review giữa hai platform (PMS-API-18, 20)

> [!abstract] Mục tiêu
> Khách của platform này đọc được review viết ở platform kia, PMS không lưu nội dung.

**Điều hướng:** ⬆ [Team 19](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Vinh Le | 01/01 | [RS-01](../phase-1/RS-01-summary-copy.md) |

## Đọc

P5 §3.5 đến §3.7, §6, §8, §10

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md).

## Việc cần làm

1. Đọc `pms.rating.partner-reviews.request`, hỏi CP nguồn bằng PMS-API-18, trả nguyên payload hoặc nguyên mã lỗi.
2. Chờ tối đa 7 giây, không trả lời thì `RATING_SOURCE_UNAVAILABLE` kèm `details.partnerSquadCode`.
3. Provider không chia sẻ thì `PROVIDER_NOT_FOUND`; `partnerSquadCode` trùng squad hỏi thì `INVALID_REQUEST`.
4. Handler của `partner-reviews` trả `Deduplication.NONE`, để PMS không lưu nội dung review (P5 §3.5).

## Definition of Done

**Riêng card này**

- [ ] Test case 6 đến 9 của P5 §11 đạt.
- [ ] Database của PMS không có nội dung review.
- [ ] Log không in nội dung review.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
