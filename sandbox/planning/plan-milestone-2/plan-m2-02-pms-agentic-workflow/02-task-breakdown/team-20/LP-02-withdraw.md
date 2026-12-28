---
tags: [planning, milestone-2, pms, task-card, pps]
task: LP-02
team: team-20
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [LP-01]
due: "01/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 LP-02 Gỡ phòng, kể cả khi lệnh gỡ đến trước (PMS-API-11)

> [!abstract] Mục tiêu
> Phòng đã gỡ không sống lại vì một lệnh đăng đến muộn.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index|Team 20]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 01/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |

## Đọc

P3 §6.2

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. So `squadCode` trước version; squad khác thì `LISTING_ID_CONFLICT`, listing giữ nguyên.
2. Phòng chưa biết: lưu mốc `WITHDRAWN` cho (`squadCode`, `roomId`), cấp `pmsListingId`, trả `OK`.
3. Sau mốc, đăng version không cao hơn thì `STALE_LISTING_VERSION`; cao hơn thì `PUBLISHED`, giữ `pmsListingId`.
4. Squad khác đăng được `roomId` mới chỉ có mốc; khi đó bỏ mốc của các squad còn lại.

## Definition of Done

**Riêng card này**

- [ ] Ba ví dụ của P3 §6.2 chạy đúng.
- [ ] Phòng gỡ biến mất khỏi view ngay; booking đã tạo không bị ảnh hưởng.
- [ ] Gửi lại cùng lệnh gỡ nhận cùng câu trả lời.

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
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
