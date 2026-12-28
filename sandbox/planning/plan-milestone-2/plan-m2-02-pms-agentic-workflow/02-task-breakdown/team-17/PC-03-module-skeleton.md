---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-03
team: team-17
pic: "Tran Nhat Minh"
status: 🟡
depends: [PC-02]
due: "29/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 PC-03 Khung bốn module, database và test ranh giới

> [!abstract] Mục tiêu
> Bốn team code song song trong một repo mà không đè lên nhau. Đóng PQ-804 (cấu trúc nghiệp vụ của Shared PMS).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Tran Nhat Minh | 29/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-02-agent-kit\|PC-02]] |

## Việc cần làm

1. Tạo package `com.roomscanner.pms.common`, `.listing`, `.search`, `.booking`, `.rating`.
2. Tạo sub-package `booking.payment` (Squad 4 viết) và interface để Booking Relay gọi, bản đầu chỉ chuyển tiếp; migration của nó ở thư mục riêng trong schema `booking`.
3. Thêm JPA, Flyway, PostgreSQL, Spring Kafka vào `pom.xml`.
4. Mỗi module một schema PostgreSQL và một thư mục migration riêng.
5. Viết test ranh giới: module không import class của module khác; chỉ `common` được dùng chung.
6. Cấu hình database qua biến môi trường, không ghi giá trị trong repo.

## Definition of Done

**Riêng card này**

- [x] `./mvnw -B -ntp verify` xanh.
- [x] Thử thêm một import từ `listing` sang `booking` thì test ranh giới đỏ, rồi gỡ đi.
- [x] Booking Relay gọi phần thanh toán qua interface, không gọi thẳng class của `booking.payment`.
- [x] App chạy với PostgreSQL local, Flyway tạo đủ 4 schema.
- [x] `GET /api/v1/status` vẫn trả 200.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [x] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Làm chung một PR: [pms-service #4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4). Đã kiểm ngày 27/12: build 12 test xanh, ba luật ranh giới đỏ khi cố tình vi phạm, app chạy với PostgreSQL local đủ 4 schema, status 200. Ngày 28/12: sửa theo review K1 đến K10, 17 test xanh.
- 28/12: code đã vào `main` qua pms-service [#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4). Chưa tick: approve của người Squad 9 (đã merge ngày 28/12 khi chưa có approve) và issue trên GitHub Project.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
