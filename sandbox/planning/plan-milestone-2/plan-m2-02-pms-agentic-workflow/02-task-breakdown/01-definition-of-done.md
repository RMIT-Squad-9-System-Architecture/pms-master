---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, definition-of-done, pps]
aliases: [PMS Definition of Done]
status: Draft
created: 2026-12-27
updated: 2026-12-27
---
# ✅ Definition of Done chung

> [!abstract] TL;DR
> Một card chỉ Done khi đủ DoD riêng của card và checklist chung theo loại dưới đây. Thiếu một ô thì card chưa Done.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

## Code trong `pms-service`

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Code trong repo portal của team

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Hạ tầng

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Kiểm liên squad

- [ ] Bằng chứng lưu trên issue để đưa vào report.
- [ ] Cập nhật trạng thái card và issue.

## 🔗 Liên kết kiến thức
- [PR Review Checklist K1 → K10](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/technical-documents/codestyles/01-pr-review-checklist.md)
- [DoD Sprint 6](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/sandbox/planning/plan-milestone-2/plan-m2-21-sprint-6-task-breakdown/05-definition-of-done.md)
