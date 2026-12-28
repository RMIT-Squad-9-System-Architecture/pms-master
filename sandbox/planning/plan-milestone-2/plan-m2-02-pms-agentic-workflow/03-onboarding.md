---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, onboarding, pps]
aliases: [PMS Onboarding]
status: Draft
created: 2026-12-27
updated: 2026-12-27
---
# 🚪 Onboarding

> [!abstract] TL;DR
> Mỗi PIC làm 7 bước chung trong ngày đầu, xong khi agent của họ tóm tắt đúng module và `verify` chạy xanh. Sau đó đọc đúng phần contract của team mình, không đọc cả 3.000 dòng.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/00-index|PLAN-PMS-M2-02]] · ← Prev [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]

## 1. Bước chung

| #   | Làm                                                                                                                                               | Xong khi                                         |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------ |
| 1   | Gửi GitHub username của PIC cho Squad 9                                                                                                           | Nhận được lời mời                                |
| 2   | Cài Git, Java 21, Docker; chọn một coding agent (Claude Code, Codex, Cursor...)                                                                   | `java -version` và `docker compose version` chạy |
| 3   | Clone `pms-master`, rồi clone `pms-service` vào `pms-master/codebase/pms-service`                                                                 | Có đủ hai thư mục                                |
| 4   | Đọc: `AGENTS.md` của `pms-service`, PMS plan §3 → §5, phần contract của team (bảng ở mục 2)                                                       | Nói được module mình nhận gì, trả gì             |
| 5   | Chạy Compose local và `./mvnw verify`, gọi `GET /api/v1/status`                                                                                   | Xanh                                             |
| 6   | Mở phiên agent đầu tiên với [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit#4.1. Onboarding\|prompt onboarding]] | PIC so câu trả lời với card và thấy khớp         |
| 7   | Nhận card đầu tiên, tạo issue trên GitHub Project của team                                                                                        | Issue có người làm và hạn                        |

## 2. Theo từng team

| Team | Đọc contract | Module | Card đầu tiên | Cần gửi cho Squad 9 |
|---|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index\|Team 17]] (PP Squad 9) | P2, P3 §7 → §10, P4 | `common`, `booking` | PC-01, rồi BR-01 | - |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/00-index\|Team 18]] (CP Squad 9) | P1, P2, P5 | `search` | LS-01 | PIC của CP |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index\|Team 19]] (CP Squad 10) | P5, P2 | `rating` | CP10-05 (chưa cần quyền), rồi RS-01 | Username; origin `successUrl` |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index\|Team 20]] (PP Squad 10) | P3 §3 → §6, P4 | `listing` | LP-01, NET-10 | Username; địa chỉ, cổng, CA của broker |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index\|Squad 4]] (PP) | P2 §6 → §10, P3 §6 → §10, §16, P4 | `booking.payment` | SEC-4, rồi BR-08 | Username; địa chỉ, cổng, CA của broker |

## 3. Lưu ý riêng

**Team 17.** Hiện một người (Tran Nhat Minh) là PIC phần Provider Portal. Đề xuất chia thêm: Hải làm `booking`, Bách làm `common`. Chờ họp chốt (PQ-3503).

**Team 18.** Đã viết part 1, 2 và 5 nên bắt đầu được ngay. Đã có quyền vào `pms-service`.

**Team 19.** Chưa vào được `pms-service`. Trong lúc chờ quyền: làm CP10-05 ở repo của mình, không cần repo PMS.

**Team 20.** Team báo có 4 người, thực tế khoảng 3 (tin ngày 13/12), và từng xin hỗ trợ phần publishing. Vì vậy `listing` chỉ có ba card nhỏ. Trong lúc chờ quyền: làm PP10-01 ở repo của mình.

**Squad 4.** Không có Customer Portal trong PMS nên không đụng `pms.search.*`, `pms.booking.*`, `pms.rating.summaries`, `pms.rating.reviews`. Broker phải đổi sang SASL/SCRAM qua TLS, ACL chỉ `pms.*`, chỉ nhận từ Máy 5 (PMS plan PM16). Squad 9 gửi địa chỉ Máy 5 qua kênh riêng, không ghi vào repo. Squad 4 code toàn bộ phần thanh toán trong `pms-service` (BR-08, BR-09, BR-10, BR-06, sub-package `booking.payment`) và phần thanh toán trong Provider Portal của mình, nên cần quyền write vào `pms-service`. Code này cũng chạy cho booking giữa Squad 9 và Squad 10; vì broker Squad 4 không có `pms.booking.*`, test bằng broker `SQUAD-9`, `SQUAD-10` local (PC-05). Phần thanh toán trong portal của squad khác do squad đó tự code. Squad 4 không hỗ trợ `listing`.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]
- [PMS plan trên `pms-master`](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md)
