---
tags: [planning, milestone-2, pms, task-card, pps]
task: S6-13
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-54, S5-56, S6-15, LP-01]
due: "04/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ S6-13 Đăng và gỡ phòng lên Shared PMS

> [!abstract] Mục tiêu
> Phòng được chia sẻ xuất hiện đúng trên PMS và biến mất khi không còn được chia.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-56-replica\|S5-56]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-15-share-room-toggle\|S6-15]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |

## Đọc

P3 §3, §4.3, §6, §12

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Dựng `SharedListing` đủ field của P3 §6.1: chỉ thành phố `VN`, `TH`; 1 đến 10 ảnh `https`; `listingVersion` tăng mỗi lần đổi.
2. Publish khi phòng, chi nhánh, hồ sơ hoặc gói đổi; gỡ với `PROVIDER_UNSHARED`, `ROOM_ARCHIVED`, `SUBSCRIPTION_ENDED`.
3. Chờ 10 giây, gửi lại sau 2, 4, 8 giây; hết 4 lần thì đánh dấu `FAILED` và để scheduler gửi lại.
4. Chỉ áp dụng câu trả lời của request mới nhất (theo `correlationId`).

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Bật chia sẻ: phòng có trên PMS, nhận `ListingAck`.
- [ ] Hết gói: phòng bị gỡ.
- [ ] `STALE_LISTING_VERSION` của bản cũ bị bỏ qua.
- [ ] Không field riêng tư nào (email đăng nhập, PayPal) đi qua PMS.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- US M2-04.3, issue #180.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
