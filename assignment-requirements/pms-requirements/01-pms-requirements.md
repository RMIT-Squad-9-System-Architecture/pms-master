---
tags: [assignment-requirements, requirements, pms]
aliases: [PMS Requirements, Yêu cầu PMS]
---
# Yêu cầu chính thức về PMS và các câu trả lời đã nhận

> [!abstract] Tóm tắt
> Note này gom nguyên văn mọi đoạn trong tài liệu chính thức nói về Property Management System (PMS) dùng chung, cùng câu trả lời nhận ngày 2026-11-22 rằng PMS làm chung giữa squad với squad, không phải giữa team với team. Các đoạn trích giữ nguyên tiếng Anh của tài liệu gốc. Cuối note là danh sách những điểm tài liệu yêu cầu các squad tự thống nhất và những câu hỏi chưa có trả lời.

**Điều hướng:** ⬆ [[assignment-requirements/pms-requirements/00-index|PMS Requirements]] · [[AGENTS|Project Rules]]

## 1. Câu trả lời về cách tổ chức PMS

| Ngày nhận | Câu hỏi | Câu trả lời |
|---|---|---|
| 2026-11-22 | Câu 4 trong email hỏi lecturer về Milestone 1: PMS bắt buộc hay nâng cao, squad nào xây và host, Squad 9 đã có squad đối tác chưa | "PMS là làm chung giữa squad & squad (not team & team)" |

Lead Team 18 chuyển lại câu trả lời này ngày 2026-11-22. Nguyên văn email trả lời chưa được lưu trong vault; khi có, dán vào mục này.

Cách hiểu hiện tại: hợp tác về PMS diễn ra giữa các squad. PMS không phải phần việc riêng của một team, và cũng không phải thỏa thuận giữa một team của squad này với một team của squad kia.

## 2. Nguyên văn yêu cầu

### 2.1. Common Requirements

**Mục 1, Purpose and Scope (trang 2):**

> RoomScanner has two subsystems: Customer Portal (CP) and Provider Portal (PP) are separate subsystems forming one squad's ecosystem. Each team is responsible for developing a subsystem. The SRS of each subsystem is provided in separate files. One advanced requirement is to provide a Cross-ecosystem operations with a shared Property Management System (PMS) to store accommodations available for booking by all joined RoomScanner from different squad(s). An example in practice is a room created in Booking.com is visible and bookable in Agoda.

**BE-U09, backend Ultimo (trang 11):**

> Communicate with other ecosystems through the Property Management System using a message broker such as Kafka.

**Mục 6.3, Ultimo Five Machines per Team (trang 13):**

> Each team uses at least five distinct machines. Machines 1-3 are dedicated to that team; Machines 4 and 5 may be shared. If both teams use this allocation and share Machines 4 and 5, the squad uses at least eight distinct machines: four backend, two frontend, one shared infrastructure, and one shared PMS machine.

**DEP-U05 (trang 13):**

> Use Machine 5 for the Property Management System and, where applicable, its supporting database and/or cache. The two teams and partner squad(s) must share this machine.

### 2.2. Customer Portal SRS

**Mục 1, phần giới thiệu (trang 2).** Provider Portal SRS trang 2 có đoạn giống hệt:

> As an advanced requirement, the RoomScanner squad collaborates with another squad serving a different subregion. Through a shared PMS, every room published for cross-platform sharing becomes visible and bookable on both platforms, with associated customer ratings and reviews available across the partnered platforms. Accommodation providers enable this access through their annual PMS subscription.

**Mục 3, Subsystem Exchange Responsibilities, dòng Cross-ecosystem PMS (trang 14):**

> **Provides** Only squad-agreed customer/order fields required by authorized PMS operations.
> **Consumes** Only squad-agreed cross-platform operations/data;
> **Partner reference** Provider Portal, partnered Squad(s), and shared PMS

### 2.3. Provider Portal SRS

**Mục 2.9, Provider paid PMS subscription and cross platform access (trang 12 và 13):**

> Each subscribing accommodation provider pays 200 USD per year to access customer and room data from any partnered platform. This is distinct from customer Premium membership. The two integrating squads agree PMS fields, identifiers, authorized operations and implementation responsibility in their contract; shared technical integration requirements still apply.

**PP-PMS-S01, Simplex (trang 13):**

> Support the provider's $200 annual PMS subscription through the selected third-party payment integration. The integrating squads document payment/service ownership and provider access implementation;
>
> Persist and display the provider's subscription status and active period in the profile page.
>
> Required evidence: Successful payment activates the provider's annual entitlement and visible status; unauthorized/unentitled data access is rejected; Shared fields and operations match the two-squad contract.

**Medium (trang 13):**

> No additional Medium feature is defined for this group.

**PP-PMS-S02, Ultimo (trang 13):**

> Permit the agreed cross-platform customer/room operations only while the premium membership is active. Access covers any partnered platform within the squads' agreed authorization and data scope.

### 2.4. Milestone 2 trên Canvas

Trích từ [[assignment-requirements/milestone-2/01-milestone-2-overview|Milestone 2 Overview]], mục Assessment Details:

> Collaboration between Squads are required to develop a Property Management System to enable booking of hotels from different platforms around the world.

## 3. Những điểm tài liệu yêu cầu các squad tự thống nhất

Mỗi dòng dưới đây là một việc mà tài liệu giao cho các squad tự quyết. Chưa điểm nào được thống nhất.

| # | Điểm cần thống nhất | Nguồn | Trạng thái |
|---|---|---|---|
| 1 | Các field, identifier và operation được phép của PMS | Provider Portal SRS mục 2.9 | Chưa thống nhất |
| 2 | Squad nào chịu trách nhiệm triển khai phần nào của PMS | Provider Portal SRS mục 2.9 | Chưa thống nhất |
| 3 | Ai sở hữu việc thanh toán và dịch vụ của gói PMS $200 mỗi năm, và cách cấp quyền truy cập cho provider | PP-PMS-S01 | Chưa thống nhất |
| 4 | Những field khách hàng/đơn hàng mà Customer Portal được gửi cho PMS, và những dữ liệu cross-platform mà Customer Portal được nhận | Customer Portal SRS mục 3 | Chưa thống nhất |
| 5 | Phạm vi quyền và dữ liệu mà provider có gói PMS còn hiệu lực được truy cập trên các platform đối tác | PP-PMS-S02 | Chưa thống nhất |
| 6 | Topic, message và cách dùng Kafka khi các ecosystem giao tiếp qua PMS | BE-U09 | Chưa thống nhất |
| 7 | Cách đưa rating và review của khách hàng sang các platform đối tác cùng với phòng được chia sẻ | Mục 1 của hai SRS | Chưa thống nhất |
| 8 | Cách dùng chung Machine 5 cho PMS và database/cache của PMS | DEP-U05 | Chưa thống nhất |
| 9 | Nơi lưu contract PMS giữa các squad | PP-PMS-S01 (Required evidence nhắc tới "two-squad contract") | Chưa thống nhất |

## 4. Câu hỏi chưa có trả lời

| # | Câu hỏi | Vì sao chưa rõ |
|---|---|---|
| 1 | PMS bắt buộc hay chỉ là yêu cầu nâng cao? | Common mục 1 và mục 1 của hai SRS gọi PMS là "advanced requirement", còn trang Milestone 2 viết "Collaboration between Squads are required to develop a Property Management System" |
| 2 | Squad đối tác của Squad 9 là squad nào? | Câu trả lời ngày 2026-11-22 chỉ nói PMS làm chung giữa các squad, chưa nêu squad đối tác |

## 🔗 Liên kết kiến thức
- [[assignment-requirements/00-index|Assignment Requirements]]
- [[assignment-requirements/milestone-2/01-milestone-2-overview|Milestone 2 Overview]]
- [[AGENTS|Project Rules and State]]
- [[technical-documents/devops/00-index|DevOps]]
