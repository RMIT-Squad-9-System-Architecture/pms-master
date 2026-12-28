---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 17"]
---
# 👥 Team 17 (Provider Portal, Squad 9)

> [!abstract] Phạm vi
> Ba mảng: lõi chung của `pms-service` (PC), module Booking Relay trừ phần thanh toán (BR), và phần Provider Portal của Squad 9 (S5, S6, PP9).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

**PIC của team:** Tran Nhat Minh, làm toàn bộ card của team.

## 🚦 Thứ tự làm

Bắt đầu bằng card số 1 của mỗi bảng, rồi làm từ trên xuống. Phần trong `pms-service` đi trước vì team khác chờ. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract, hoặc làm card ở bảng còn lại. PC-02 đến PC-07 đã ở `main` nên không ghi trong cột "Cần trước".

### PMS: broker, deploy và Booking Relay

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-08-squad9-broker-user\|PC-08]] | Cho PMS vào broker của Squad 9 | 29/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-09-deploy-machine-5\|PC-09]] | Đưa PMS có nghiệp vụ lên Máy 5 | 30/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-08-squad9-broker-user\|PC-08]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] | Chuyển báo giá (PMS-API-06, 12) | 31/12 | Không |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | Chuyển tạo booking (PMS-API-07, 13) | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]] | Đối soát và CREATE_RESOLVED | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] | Chuyển hủy (PMS-API-08, 14) | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |
| 7 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] | Chuyển quyết định của lễ tân (PMS-API-15, 09) | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |
| 8 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-07-operator-replay\|BR-07]] | Gửi lại outcome khi squad báo bị mất | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] (Squad 4) |

### Provider Portal

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] | Topic và biến môi trường cho PMS Integration | 28/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] | Mua, gia hạn, tự động gia hạn gói PMS 200 USD | 30/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-56-replica\|S5-56]] | Bản sao provider, chi nhánh, phòng từ event | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-55-subscription-expired\|S5-55]] | Gói hết hạn thì chặn thao tác PMS | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-15-share-room-toggle\|S6-15]] | API và nút bật chia sẻ phòng | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-13-publish-rooms\|S6-13]] | Đăng và gỡ phòng lên Shared PMS | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-56-replica\|S5-56]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-15-share-room-toggle\|S6-15]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] (Team 20) |
| 7 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] | Booking nhận quote, create, cancel từ PMS | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |
| 8 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-14-partner-booking-bridge\|S6-14]] | PMS Integration chuyển booking partner sang Booking | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-13-publish-rooms\|S6-13]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] |
| 9 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-01-partner-payment\|PP9-01]] | Thu tiền PayPal cho booking partner | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] |
| 10 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-02-partner-refunds\|PP9-02]] | Hoàn tiền và báo trạng thái hoàn | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-01-partner-payment\|PP9-01]] |

## 📚 Danh sách

| ID | Việc | Cần trước | Hạn | Trạng thái |
|---|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-01-repo-access\|PC-01]] | Mở quyền pms-service an toàn | - | 28/12 | ⚫ Không làm |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-02-agent-kit\|PC-02]] | AGENTS.md và bộ kit cho agent trong pms-service | - | 28/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] | Khung bốn module, database và test ranh giới | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-02-agent-kit\|PC-02]] | 29/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]] | Kafka nhiều broker theo từng squad | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] | 29/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-05-local-compose\|PC-05]] | Môi trường local cho mọi squad | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] | 29/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]] | Bảng listing dùng chung và view chỉ đọc | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] | 29/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | Fixture từ ví dụ trong contract | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] | 29/12 | 🟡 Đã merge |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-08-squad9-broker-user\|PC-08]] | Cho PMS vào broker của Squad 9 | - | 29/12 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-09-deploy-machine-5\|PC-09]] | Đưa PMS có nghiệp vụ lên Máy 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-08-squad9-broker-user\|PC-08]] | 30/12 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] | Chuyển báo giá (PMS-API-06, 12) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]] | 31/12 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | Chuyển tạo booking (PMS-API-07, 13) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] | 02/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]] | Đối soát và CREATE_RESOLVED | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | 03/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] | Chuyển hủy (PMS-API-08, 14) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | 03/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] | Chuyển quyết định của lễ tân (PMS-API-15, 09) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | 04/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-07-operator-replay\|BR-07]] | Gửi lại outcome khi squad báo bị mất | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] | 06/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] | Topic và biến môi trường cho PMS Integration | - | 28/12 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] | Mua, gia hạn, tự động gia hạn gói PMS 200 USD | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] | 30/12 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-55-subscription-expired\|S5-55]] | Gói hết hạn thì chặn thao tác PMS | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] | 03/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-56-replica\|S5-56]] | Bản sao provider, chi nhánh, phòng từ event | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] | 03/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-15-share-room-toggle\|S6-15]] | API và nút bật chia sẻ phòng | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] | 04/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-13-publish-rooms\|S6-13]] | Đăng và gỡ phòng lên Shared PMS | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-56-replica\|S5-56]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-15-share-room-toggle\|S6-15]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | 04/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] | Booking nhận quote, create, cancel từ PMS | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] | 05/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-14-partner-booking-bridge\|S6-14]] | PMS Integration chuyển booking partner sang Booking | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-13-publish-rooms\|S6-13]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] | 06/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-01-partner-payment\|PP9-01]] | Thu tiền PayPal cho booking partner | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] | 05/01 | ⚪ |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-02-partner-refunds\|PP9-02]] | Hoàn tiền và báo trạng thái hoàn | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-01-partner-payment\|PP9-01]] | 06/01 | ⚪ |

## Lưu ý

- Một người làm cả lõi chung, Booking Relay và phần Provider Portal (PQ-3503). Squad 4 chờ BR-01 đến BR-05 mới làm tiếp được phần thanh toán, nên làm các card này sớm.
- Toàn bộ phần thanh toán trong `pms-service` (BR-06, BR-08, BR-09, BR-10) do Squad 4 code; BR-01, BR-02, BR-04, BR-05 gọi qua interface của `booking.payment`. PP9-01, PP9-02 vẫn do Team 17 code.
- PP9-01, PP9-02 (thu tiền và hoàn tiền cho booking partner, contract part 4) **chưa có trong Sprint 5, 6**. Đây là phần thêm ngoài 27.5 giờ PMS của Sprint 6.
- S5-54 đến S6-16 giữ mã và hạn của [I07 ở Sprint 6](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/sandbox/planning/plan-milestone-2/plan-m2-21-sprint-6-task-breakdown/02-screen-domains/07-pms.md).

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
