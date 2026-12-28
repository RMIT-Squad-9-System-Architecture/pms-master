---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-01
team: team-17
pic: "Tran Nhat Minh"
status: ⚫
depends: []
due: "28/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🔧 PC-01 Mở quyền pms-service an toàn

> [!abstract] Mục tiêu
> Người của Squad 10 push được code PMS mà không chạm được máy và token deploy của Squad 9.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Hạ tầng | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 28/12 | Không |

## Việc cần làm

1. Owner của org gỡ `pms-service` khỏi runner group `pp-runners` (Org Settings, Actions, Runner groups).
2. Xóa biến `PP_RUNNER` của repo `pms-service`.
3. Sửa `.github/workflows/ci.yml`: bỏ bước deploy sang `pps-deploy`; xóa secret `PPS_DEPLOY_DISPATCH_TOKEN`.
4. Ghi vào README cách deploy tay: `gh workflow run deploy.yml -R RMIT-Squad-9-System-Architecture/pps-deploy -f service=pms -f tag=pms-vX.Y.Z`.
5. Nhận GitHub username của PIC Team 19, Team 20, Squad 4, cấp quyền write.
6. Báo kênh chung: từ nay chỉ Squad 9 deploy PMS.

## Definition of Done

**Riêng card này**

- [ ] Trang Runner groups của `pp-runners` không còn `pms-service` (có ảnh).
- [ ] `gh variable list` và `gh secret list` của `pms-service` không còn `PP_RUNNER`, `PPS_DEPLOY_DISPATCH_TOKEN`.
- [ ] PIC Team 19, Team 20 và Squad 4 xác nhận đã clone và push được một branch.
- [ ] Deploy tay một tag có sẵn chạy xanh, `GET /api/v1/status` trả version đó.

**Chung**

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Quota phút GitHub dự kiến reset khoảng 01/01. Trước đó reviewer chạy `./mvnw verify` trên máy mình.
- 28/12: Tran Nhat Minh quyết định giữ runner và token deploy, cấp thẳng quyền write cho PIC của các team. Các bước trên không làm; card đóng, không tính là Done (PQ-3501).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
