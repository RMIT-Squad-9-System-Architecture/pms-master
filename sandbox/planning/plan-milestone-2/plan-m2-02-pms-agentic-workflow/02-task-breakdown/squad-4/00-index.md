---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Squad 4"]
---
# 👥 Squad 4 (Provider Portal, và mọi code thanh toán trong pms-service)

> [!abstract] Phạm vi
> Toàn bộ code thanh toán trong `pms-service` (BR-08, BR-09, BR-10, BR-06), Provider Portal của Squad 4 (PP4) và bảo mật broker (SEC-4).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

**PIC của team:** Khong Quoc Khanh, Le Nguyen Khuong Duy.

## 🚦 Thứ tự làm

Bắt đầu bằng card số 1 của mỗi bảng, rồi làm từ trên xuống. Phần trong `pms-service` đi trước vì team khác chờ. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract, hoặc làm card ở bảng còn lại. PC-02 đến PC-07 đã ở `main` nên không ghi trong cột "Cần trước".

### Trong pms-service (thanh toán)

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | Payment trong báo giá (PMS-API-06, 12) | 01/01 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | Payment khi tạo booking (PMS-API-07, 13) | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] (Team 17) |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | Payment khi hủy và khi lễ tân quyết định (PMS-API-08, 14, 15) | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17) |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] | Chuyển trạng thái hoàn tiền (FUNDS_UPDATED) | 05/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17) |

### Provider Portal và broker

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/SEC-4-broker-security\|SEC-4]] | Bật TLS, SCRAM và ACL trên broker Squad 4 | 31/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-01-publish-rooms\|PP4-01]] | Đăng và gỡ phòng từ Provider Portal | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/SEC-4-broker-security\|SEC-4]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-02-partner-quote\|PP4-02]] | Trả báo giá kèm link trả tiền | 03/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] (Team 17), [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]] | Tạo booking partner sau khi kiểm tiền | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-02-partner-quote\|PP4-02]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] (Team 17), [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-04-cancel-and-decision\|PP4-04]] | Hủy booking và quyết định của lễ tân | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17), [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-05-refunds\|PP4-05]] | Hoàn tiền và báo trạng thái hoàn | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] |
| 7 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-06-partner-ratings\|PP4-06]] | Xem rating từ platform khác | 06/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] (Team 19) |

## 📚 Danh sách

| ID | Việc | Cần trước | Hạn |
|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/SEC-4-broker-security\|SEC-4]] | Bật TLS, SCRAM và ACL trên broker Squad 4 | - | 31/12 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | Payment trong báo giá (PMS-API-06, 12) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 01/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | Payment khi tạo booking (PMS-API-07, 13) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | Payment khi hủy và khi lễ tân quyết định (PMS-API-08, 14, 15) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] | Chuyển trạng thái hoàn tiền (FUNDS_UPDATED) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] | 05/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-01-publish-rooms\|PP4-01]] | Đăng và gỡ phòng từ Provider Portal | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/SEC-4-broker-security\|SEC-4]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-02-partner-quote\|PP4-02]] | Trả báo giá kèm link trả tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]] | Tạo booking partner sau khi kiểm tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-02-partner-quote\|PP4-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-04-cancel-and-decision\|PP4-04]] | Hủy booking và quyết định của lễ tân | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-05-refunds\|PP4-05]] | Hoàn tiền và báo trạng thái hoàn | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] | 06/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-06-partner-ratings\|PP4-06]] | Xem rating từ platform khác | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | 06/01 |

## Lưu ý

- Cần quyền write vào `pms-service` (PC-01).
- Phạm vi (người dùng xác nhận ngày 27/12): mọi code thanh toán trong `pms-service` theo contract part 4, và Provider Portal của Squad 4. Phần thanh toán trong portal của squad khác do squad đó tự code.
- Booking giữa Squad 9 và Squad 10 cũng đi qua `booking.payment`, nên BR-08 đến BR-10 và BR-06 chặn cả luồng không có phòng Squad 4.
- Không có Customer Portal trong PMS: broker Squad 4 không có `pms.search.*`, `pms.booking.*`, `pms.rating.summaries`, `pms.rating.reviews`.
- Repo chỉ ghi Squad 4 nhận **soạn phần contract** thanh toán (tin 12 ngày 13/12, bản soạn ở tin 63). Việc code phần này ghi theo xác nhận của người dùng ngày 27/12.
- PM14 của PMS plan ghi Squad 4 không xây module nào. Phần thanh toán nằm trong Booking Relay, cần ghi thêm vào PMS plan §4, §13 và để Squad 10 xem.
- Phòng Squad 4 chỉ được bật sau khi Team 20 và Squad 4 xác nhận PM14 đến PM17 và chạy thử thật đạt (PM16).

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
