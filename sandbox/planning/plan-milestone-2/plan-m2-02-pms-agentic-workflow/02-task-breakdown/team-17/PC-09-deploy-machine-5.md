---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-09
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [PC-03, PC-04, PC-08]
due: "30/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🔧 PC-09 Đưa PMS có nghiệp vụ lên Máy 5

> [!abstract] Mục tiêu
> PMS thật chạy trên môi trường chung để các squad nối vào. Mốc G3 (29/12) trễ một ngày.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Hạ tầng | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 30/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-08-squad9-broker-user\|PC-08]] |

## Việc cần làm

1. PR `pps-deploy`: cho `pms-1`, `pms-2` các biến `SPRING_PROFILES_ACTIVE=prod`, `PMS_DB_URL`, `PMS_DB_USERNAME`, `PMS_DB_PASSWORD` và biến broker; bật PostgreSQL trên Máy 5. Thiếu `prod` thì app chạy profile `local` và tìm database ở `localhost`.
2. Rà lại cổng 443: PQ-812 mở cho mọi IP vì khung chưa giữ dữ liệu, điều này hết đúng. Chỉ để public endpoint status.
3. Đẩy tag `pms-v0.2.0`, deploy tay.
4. Kiểm log có `correlationId` và không có dữ liệu khách.

## Definition of Done

**Riêng card này**

- [ ] `GET /api/v1/status` trả version mới ở cả hai instance.
- [ ] Gửi một message thử trên broker Squad 9 và nhận được response.
- [ ] Flyway chạy đúng một lần khi hai instance cùng khởi động.
- [ ] Endpoint ngoài status không gọi được từ internet.

**Chung**

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## Ghi chú

- 28/12: PC-03 và PC-04 đã ở `main`, còn chờ PC-08. Biến broker là `PMS_KAFKA_SQUAD9_*`, `PMS_KAFKA_SQUAD10_*`, `PMS_KAFKA_SQUAD4_*` (`BOOTSTRAP_SERVERS`, `USERNAME`, `PASSWORD`, `TRUSTSTORE`); squad để trống bootstrap thì không được nối.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
