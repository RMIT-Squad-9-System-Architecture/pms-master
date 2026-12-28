---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 18"]
---
# 👥 Team 18 (Customer Portal, Squad 9)

> [!abstract] Phạm vi
> Module Listing Search (LS) trong `pms-service`, và phần Customer Portal của Squad 9 gọi PMS (CP9).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

**PIC của team:** Dao Duc Lam.

## 🚦 Thứ tự làm

Bắt đầu bằng card số 1 của mỗi bảng, rồi làm từ trên xuống. Phần trong `pms-service` đi trước vì team khác chờ. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract, hoặc làm card ở bảng còn lại. PC-02 đến PC-07 đã ở `main` nên không ghi trong cột "Cần trước".

### Trong pms-service (tìm phòng)

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | Danh sách thành phố của squad khác (PMS-API-01) | 31/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-02-providers\|LS-02]] | Tìm provider và chi tiết provider (PMS-API-02, 03) | 01/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-03-rooms\|LS-03]] | Danh sách phòng và chi tiết phòng (PMS-API-04, 05) | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] |

### Customer Portal

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-01-search-client\|CP9-01]] | Tìm phòng của squad khác trên CP | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-05-rating-source\|CP9-05]] | Trả lời rating của khách mình (PMS-API-17, 18) | 04/01 | Không |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-02-quote-and-pay\|CP9-02]] | Báo giá và chuyển khách sang trang trả tiền | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-01-search-client\|CP9-01]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] (Squad 4) |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-03-create-booking\|CP9-03]] | Tạo booking khi khách trả xong | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-02-quote-and-pay\|CP9-02]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] (Squad 4) |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-04-cancel-and-outcome\|CP9-04]] | Hủy phòng và xử lý outcome | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-03-create-booking\|CP9-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] (Squad 4) |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-06-rating-display\|CP9-06]] | Hiện rating và review của platform khác | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-05-rating-source\|CP9-05]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]] (Team 19), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] (Team 19) |

## 📚 Danh sách

| ID | Việc | Cần trước | Hạn |
|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | Danh sách thành phố của squad khác (PMS-API-01) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 31/12 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-02-providers\|LS-02]] | Tìm provider và chi tiết provider (PMS-API-02, 03) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | 01/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-03-rooms\|LS-03]] | Danh sách phòng và chi tiết phòng (PMS-API-04, 05) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-01-search-client\|CP9-01]] | Tìm phòng của squad khác trên CP | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-02-quote-and-pay\|CP9-02]] | Báo giá và chuyển khách sang trang trả tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-01-search-client\|CP9-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-03-create-booking\|CP9-03]] | Tạo booking khi khách trả xong | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-02-quote-and-pay\|CP9-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-04-cancel-and-outcome\|CP9-04]] | Hủy phòng và xử lý outcome | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-03-create-booking\|CP9-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | 05/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-05-rating-source\|CP9-05]] | Trả lời rating của khách mình (PMS-API-17, 18) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-06-rating-display\|CP9-06]] | Hiện rating và review của platform khác | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-05-rating-source\|CP9-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | 05/01 |

## Lưu ý

- Team 18 viết part 1, 2 và 5 của contract nên bắt đầu được ngay.
- CP chỉ nói chuyện với PMS qua broker của Squad 9, không gọi thẳng PP của squad khác.
- Phần thanh toán trong portal của team vẫn do team tự code. Squad 4 chỉ code phần thanh toán trong `pms-service`.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
