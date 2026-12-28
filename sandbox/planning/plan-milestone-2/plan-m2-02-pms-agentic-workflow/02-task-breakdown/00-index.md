---
id: PLAN-PMS-M2-02
tags: [moc, planning, milestone-2, pms, task-breakdown, pps]
aliases: [PMS Task Breakdown]
---
# 🧩 Task Breakdown (Mục lục)

> [!abstract] Phạm vi
> 69 task card, mỗi team một folder, mỗi ID một file gồm việc cần làm và Definition of Done dạng checkbox. PIC chưa nhận việc ghi `[CẦN ĐIỀN]`. Hạn là đề xuất, khớp Sprint 6 và mốc đóng băng 09/01. Chưa ước lượng giờ.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/00-index|PLAN-PMS-M2-02]] · ← Prev [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/01-workflow|Workflow]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]]

## 📚 Danh sách

| Folder | Vai trò | Số card | ID |
|---|---|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index\|Team 17]] | Provider Portal, Squad 9 | 25 | PC-01, PC-02, PC-03, PC-04, PC-05, PC-06, PC-07, PC-08, PC-09, BR-01, BR-02, BR-03, BR-04, BR-05, BR-07, S5-57, S5-54, S5-55, S5-56, S6-15, S6-13, S6-16, S6-14, PP9-01, PP9-02 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/00-index\|Team 18]] | Customer Portal, Squad 9 | 9 | LS-01, LS-02, LS-03, CP9-01, CP9-02, CP9-03, CP9-04, CP9-05, CP9-06 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index\|Team 19]] | Customer Portal, Squad 10 | 9 | RS-01, RS-02, RS-03, CP10-01, CP10-02, CP10-03, CP10-04, CP10-05, CP10-06 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index\|Team 20]] | Provider Portal, Squad 10 | 10 | LP-01, LP-02, LP-03, NET-10, PP10-01, PP10-02, PP10-03, PP10-04, PP10-05, PP10-06 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index\|Squad 4]] | Provider Portal, và mọi code thanh toán trong pms-service | 11 | SEC-4, BR-08, BR-09, BR-10, BR-06, PP4-01, PP4-02, PP4-03, PP4-04, PP4-05, PP4-06 |
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/end-to-end/00-index\|End-to-end]] | Nhiều team | 5 | E2E-01, E2E-02, E2E-03, E2E-04, E2E-05 |

| Note | Nội dung |
|---|---|
| [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done\|Definition of Done chung]] | Checklist chung theo loại card |

## Trạng thái ngày 28/12

| Card | Trạng thái |
|---|---|
| PC-02 đến PC-07 | 🟡 Code đã ở `main` (pms-service [#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Chưa Done: còn approve, issue và vài ô riêng ghi trong từng card |
| PC-01 | ⚫ Không làm, theo quyết định giữ runner và token |
| PC-08, PC-09 | ⚪ Chưa làm; PMS chưa deploy nên chưa chạy E2E được |
| Card còn lại | ⚪ Chưa bắt đầu |

PIC của team: Team 17 Tran Nhat Minh, Team 18 Dao Duc Lam, Team 19 Vinh Le, Team 20 Nguyen Phu Minh Quang, Squad 4 Khong Quoc Khanh, Le Nguyen Khuong Duy.

## Cách đọc một card

Mỗi card có: mục tiêu, mục contract cần đọc, việc cần làm theo thứ tự, DoD riêng và DoD chung, chỗ ghi câu hỏi. Ký hiệu `P1` đến `P5` là part 1 đến 5 của [PMS contract](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/00-index.md). Một card là một phiên agent và một PR.

## Module và team chủ

| Package | Module | Team | PMS-API |
|---|---|---|---|
| `common` | Lõi chung | Team 17 | Envelope, Kafka |
| `listing` | Listing Publication | Team 20 | 10, 11 |
| `search` | Listing Search | Team 18 | 01 đến 05 |
| `booking` | Booking Relay | Team 17 | 06 đến 09, 12 đến 15 |
| `booking.payment` | Phần thanh toán của Booking Relay | Squad 4 | Field và luật thanh toán trong 06 đến 09, 12 đến 15; outcome hoàn tiền |
| `rating` | Rating Sharing | Team 19 | 16 đến 20 |

## Thứ tự chính

```mermaid
flowchart LR
    A["PC: lõi chung<br/>28 đến 30/12"] --> B["LP, LS<br/>đăng và tìm<br/>31/12 đến 02/01"]
    A --> C["BR<br/>báo giá, đặt, hủy<br/>31/12 đến 05/01"]
    A --> D["RS<br/>rating<br/>04 đến 05/01"]
    B --> E["CP và PP<br/>của từng squad<br/>02 đến 06/01"]
    C --> E
    D --> E
    E --> F["E2E<br/>07 đến 08/01"]
    style A fill:#00224F,stroke:#001433,color:#ffffff
    style B fill:#0047AB,stroke:#00224F,color:#ffffff
    style C fill:#0047AB,stroke:#00224F,color:#ffffff
    style D fill:#0047AB,stroke:#00224F,color:#ffffff
    style E fill:#8A5300,stroke:#5c3700,color:#ffffff
    style F fill:#12693A,stroke:#0b4526,color:#ffffff
```

## Mốc kiểm

| Mốc | Phải có | Nếu không đạt |
|---|---|---|
| 29/12 | PC-01 đến PC-08 xong | Module làm trên `main` của pms-service, không chờ |
| 31/12 | Mỗi module có PR đầu tiên | Squad 9 làm bản tối thiểu theo PMS plan §4: Team 17 lo Listing Publication, Team 18 lo Rating Sharing |
| 04/01 | Đăng, tìm, đặt chạy giữa Squad 9 và Squad 10 | Cắt rating, giữ đăng, tìm, đặt |
| 09/01 | Đóng băng | Squad nào chưa nối thì tắt cấu hình squad đó, không chặn squad khác |

## 🔗 Liên kết kiến thức
- [I07 ở Sprint 6](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/sandbox/planning/plan-milestone-2/plan-m2-21-sprint-6-task-breakdown/02-screen-domains/07-pms.md)
