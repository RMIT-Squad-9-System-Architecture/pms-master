---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, task-breakdown, pps]
aliases: [PMS Task Breakdown]
---

# 🧩 Task Breakdown: việc trong pms-service

> [!abstract] Phạm vi
> 23 card, chỉ gồm việc để `pms-service` chạy được: code, broker, deploy. Việc trong portal của từng squad do team đó tự lên kế hoạch. Hạn cuối: Chủ nhật 03/01/2027.

**Điều hướng:** ⬆ [PLAN-PMS-M2-02](../00-index.md) · [Definition of Done](01-definition-of-done.md) · [Onboarding](../03-onboarding.md) · [Agent Kit](../04-agent-kit.md)

## 👥 Mở trang của team mình

| Team | PIC | Package | Card | Bắt đầu bằng |
|---|---|---|---|---|
| [Team 17](team-17/00-index.md) | Tran Nhat Minh | `common`, `booking` | 8 | [PC-08](team-17/PC-08-squad9-broker-user.md) |
| [Team 18](team-18/00-index.md) | Dao Duc Lam | `search` | 3 | [LS-01](team-18/LS-01-cities.md) |
| [Team 19](team-19/00-index.md) | Vinh Le | `rating` | 3 | [RS-01](team-19/RS-01-summary-copy.md) |
| [Team 20](team-20/00-index.md) | Nguyen Phu Minh Quang | `listing` | 4 | [NET-10](team-20/NET-10-broker-access.md) |
| [Squad 4](squad-4/00-index.md) | Khong Quoc Khanh, Le Nguyen Khuong Duy | `booking.payment` | 5 | [SEC-4](squad-4/SEC-4-broker-security.md) |

## 📅 Hạn

Hạn cuối của PMS: **Chủ nhật 03/01/2027**. Hạn từng card là đề xuất.

| Team | Đến 31/12 | Đến 01/01 | Đến 03/01 (CN) |
|---|---|---|---|
| Team 17 | [PC-08](team-17/PC-08-squad9-broker-user.md), [PC-09](team-17/PC-09-deploy-machine-5.md), [BR-01](team-17/BR-01-quote-relay.md), [BR-02](team-17/BR-02-create-relay.md) | [BR-03](team-17/BR-03-reconcile-create-resolved.md), [BR-04](team-17/BR-04-cancel-relay.md), [BR-05](team-17/BR-05-receptionist-decision.md) | [BR-07](team-17/BR-07-operator-replay.md) |
| Team 18 | [LS-01](team-18/LS-01-cities.md) | [LS-02](team-18/LS-02-providers.md) | [LS-03](team-18/LS-03-rooms.md) |
| Team 19 | [RS-01](team-19/RS-01-summary-copy.md) | - | [RS-02](team-19/RS-02-review-relay.md), [RS-03](team-19/RS-03-partner-summaries.md) |
| Team 20 | [NET-10](team-20/NET-10-broker-access.md), [LP-01](team-20/LP-01-publish.md) | [LP-02](team-20/LP-02-withdraw.md) | [LP-03](team-20/LP-03-subscription-end.md) |
| Squad 4 | [SEC-4](squad-4/SEC-4-broker-security.md), [BR-08](squad-4/BR-08-payment-quote.md) | [BR-09](squad-4/BR-09-payment-create.md) | [BR-10](squad-4/BR-10-payment-cancel.md), [BR-06](squad-4/BR-06-refund-outcome.md) |

| Mốc | Phải có | Nếu không đạt |
|---|---|---|
| 31/12 | Mỗi module có PR đầu tiên; broker các squad nối được | Squad 9 làm bản tối thiểu để còn demo (PMS plan §4): Team 17 lo Listing Publication, Team 18 lo Rating Sharing |
| 02/01 | Đăng, tìm, đặt chạy được giữa Squad 9 và Squad 10 | Cắt rating, giữ đăng, tìm, đặt |
| 03/01 (CN) | Chạy thử từ đầu đến cuối bằng portal thật của các team, rồi đóng băng PMS | Squad nào chưa nối thì tắt cấu hình squad đó, không chặn squad khác |

## ⏳ Card phải chờ team khác

| Card | Của | Chờ |
|---|---|---|
| [BR-07](team-17/BR-07-operator-replay.md) | Team 17 | [BR-06](squad-4/BR-06-refund-outcome.md) (Squad 4) |
| [BR-09](squad-4/BR-09-payment-create.md) | Squad 4 | [BR-02](team-17/BR-02-create-relay.md) (Team 17) |
| [BR-10](squad-4/BR-10-payment-cancel.md) | Squad 4 | [BR-04](team-17/BR-04-cancel-relay.md) (Team 17), [BR-05](team-17/BR-05-receptionist-decision.md) (Team 17) |
| [BR-06](squad-4/BR-06-refund-outcome.md) | Squad 4 | [BR-03](team-17/BR-03-reconcile-create-resolved.md) (Team 17), [BR-05](team-17/BR-05-receptionist-decision.md) (Team 17) |

## 🔁 Cách làm một card

1. Chọn card đã đủ mục "Cần trước", tạo issue trên GitHub Project. PIC đang ghi là PIC của team; giao cho người khác thì sửa.
2. Tách branch `feature/<tên>/<việc>` từ `main` của `pms-service`.
3. Giao card cho agent (chạy từ thư mục `pms-master`, `pms-service` nằm ở `codebase/pms-service`), duyệt kế hoạch rồi mới cho code:

   ```text
   Đọc codebase/pms-service/AGENTS.md rồi làm card <ID> trong
   sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown.
   Trước khi code, liệt kê các ca phải đúng và kế hoạch ngắn, rồi chờ mình duyệt.
   ```

4. Viết test từ ví dụ contract trước, chỉ sửa module của mình.
5. `./mvnw verify` xanh, cho một phiên agent khác review.
6. Mở PR ghi mã card, người Squad 9 approve rồi merge.
7. Tick đủ ô [Definition of Done](01-definition-of-done.md) mới đổi card sang Done.
