---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, pps]
aliases: ["PLAN-PMS-M2-02 Team 20"]
---
# 👥 Team 20 (Provider Portal, Squad 10)

> [!abstract] Phạm vi
> Module Listing Publication (LP) trong `pms-service`, và phần Provider Portal của Squad 10 (PP10, NET-10).

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

**PIC của team:** Nguyen Phu Minh Quang.

## 🚦 Thứ tự làm

Bắt đầu bằng card số 1 của mỗi bảng, rồi làm từ trên xuống. Phần trong `pms-service` đi trước vì team khác chờ. ⏳ là phải chờ team khác: nếu chưa xong thì viết test trước từ ví dụ contract, hoặc làm card ở bảng còn lại. PC-02 đến PC-07 đã ở `main` nên không ghi trong cột "Cần trước".

### Trong pms-service (đăng phòng)

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | Nhận đăng và cập nhật phòng (PMS-API-10) | 31/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-02-withdraw\|LP-02]] | Gỡ phòng, kể cả khi lệnh gỡ đến trước (PMS-API-11) | 01/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-03-subscription-end\|LP-03]] | Gỡ phòng khi gói hết hạn và đăng lại khi gia hạn | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |

### Provider Portal và broker

| # | Card | Việc | Hạn | Cần trước |
|---|---|---|---|---|
| 1 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/NET-10-broker-access\|NET-10]] | Cho PMS vào broker của Squad 10 | 31/12 | Không |
| 2 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-01-publish-rooms\|PP10-01]] | Đăng và gỡ phòng từ Provider Portal | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |
| 3 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-02-partner-quote\|PP10-02]] | Trả báo giá kèm link trả tiền | 03/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] (Squad 4) |
| 4 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]] | Tạo booking partner sau khi kiểm tiền | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-02-partner-quote\|PP10-02]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] (Squad 4) |
| 5 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-04-cancel-and-decision\|PP10-04]] | Hủy booking và quyết định của lễ tân | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] (Team 17), ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] (Squad 4) |
| 6 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-05-refunds\|PP10-05]] | Hoàn tiền và báo trạng thái hoàn | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]], ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] (Squad 4) |
| 7 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-06-partner-ratings\|PP10-06]] | Xem rating từ platform khác | 06/01 | ⏳ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] (Team 19) |

## 📚 Danh sách

| ID | Việc | Cần trước | Hạn |
|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | Nhận đăng và cập nhật phòng (PMS-API-10) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] | 31/12 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-02-withdraw\|LP-02]] | Gỡ phòng, kể cả khi lệnh gỡ đến trước (PMS-API-11) | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | 01/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-03-subscription-end\|LP-03]] | Gỡ phòng khi gói hết hạn và đăng lại khi gia hạn | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/NET-10-broker-access\|NET-10]] | Cho PMS vào broker của Squad 10 | - | 31/12 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-01-publish-rooms\|PP10-01]] | Đăng và gỡ phòng từ Provider Portal | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] | 02/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-02-partner-quote\|PP10-02]] | Trả báo giá kèm link trả tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]] | Tạo booking partner sau khi kiểm tiền | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-02-partner-quote\|PP10-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] | 03/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-04-cancel-and-decision\|PP10-04]] | Hủy booking và quyết định của lễ tân | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] | 04/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-05-refunds\|PP10-05]] | Hoàn tiền và báo trạng thái hoàn | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-03-partner-create\|PP10-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] | 06/01 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-06-partner-ratings\|PP10-06]] | Xem rating từ platform khác | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] | 06/01 |

## Lưu ý

- Team báo có 4 người, thực tế khoảng 3 (tin ngày 13/12). Khối việc PP10 gồm cả thu và hoàn tiền nên nặng. Cần thống nhất sớm việc nào cắt.
- Với M1, Squad 10 chưa bảo đảm `keyClosed`, nên đơn của phòng Squad 10 có thể ở `OUTCOME_UNKNOWN` lâu (P3 §14).
- Phần thanh toán trong portal của team vẫn do team tự code. Squad 4 chỉ code phần thanh toán trong `pms-service`.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
