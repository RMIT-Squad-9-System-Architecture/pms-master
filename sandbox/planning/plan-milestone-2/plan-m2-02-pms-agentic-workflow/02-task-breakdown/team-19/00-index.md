---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 19"]
---
# 👥 Team 19 (Customer Portal, Squad 10)

> [!abstract] Phạm vi
> Module Rating Sharing (RS) trong `pms-service`, và phần Customer Portal của Squad 10 gọi PMS (CP10).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

**PIC của team:** Vinh Le.

## 🚦 Thứ tự làm

Bắt đầu bằng card số 1 của mỗi bảng, rồi làm từ trên xuống. Phần trong `pms-service` đi trước vì team khác chờ. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract, hoặc làm card ở bảng còn lại. PC-02 đến PC-07 đã ở `main` nên không ghi trong cột "Cần trước".

### Trong pms-service (rating)

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] | Bản sao điểm rating và cách gộp (PMS-API-17) | 04/01 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]] | Chuyển review giữa hai platform (PMS-API-18, 20) | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | Trả điểm cho CP và PP (PMS-API-16, 19) | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] |

### Customer Portal

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-05-rating-source\|CP10-05]] | Trả lời rating của khách mình (PMS-API-17, 18) | 04/01 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-01-search-client\|CP10-01]] | Tìm phòng của squad khác trên CP | 02/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] (Team 18) |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-02-quote-and-pay\|CP10-02]] | Báo giá và chuyển khách sang trang trả tiền | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-01-search-client\|CP10-01]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] (Squad 4) |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-03-create-booking\|CP10-03]] | Tạo booking khi khách trả xong | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-02-quote-and-pay\|CP10-02]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] (Squad 4) |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-04-cancel-and-outcome\|CP10-04]] | Hủy phòng và xử lý outcome | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-03-create-booking\|CP10-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] (Squad 4) |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-06-rating-display\|CP10-06]] | Hiện rating và review của platform khác | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-05-rating-source\|CP10-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] |

## 📚 Danh sách

| ID | Việc | Cần trước | Hạn |
|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] | Bản sao điểm rating và cách gộp (PMS-API-17) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]] | Chuyển review giữa hai platform (PMS-API-18, 20) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] | 05/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | Trả điểm cho CP và PP (PMS-API-16, 19) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] | 05/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-01-search-client\|CP10-01]] | Tìm phòng của squad khác trên CP | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-02-quote-and-pay\|CP10-02]] | Báo giá và chuyển khách sang trang trả tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-01-search-client\|CP10-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-03-create-booking\|CP10-03]] | Tạo booking khi khách trả xong | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-02-quote-and-pay\|CP10-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-04-cancel-and-outcome\|CP10-04]] | Hủy phòng và xử lý outcome | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-03-create-booking\|CP10-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | 05/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-05-rating-source\|CP10-05]] | Trả lời rating của khách mình (PMS-API-17, 18) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-06-rating-display\|CP10-06]] | Hiện rating và review của platform khác | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-05-rating-source\|CP10-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | 05/01 |

## Lưu ý

- Chưa vào được `pms-service` cho tới khi PC-01 xong. Trong lúc chờ làm CP10-05 ở repo của mình.
- Origin `successUrl` của `SQUAD-10` cho test, demo, production chưa chốt (P4 §10 điểm 4): gửi cho Team 17 sớm.
- Phần thanh toán trong portal của team vẫn do team tự code. Squad 4 chỉ code phần thanh toán trong `pms-service`.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
