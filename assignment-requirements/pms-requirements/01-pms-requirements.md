---
tags: [assignment-requirements, requirements, pms]
aliases: [PMS Requirements, Yêu cầu PMS]
---
# Yêu cầu chính thức về PMS và các câu trả lời đã nhận

> [!abstract] Tóm tắt
> Note này gom nguyên văn mọi đoạn trong tài liệu chính thức nói về Property Management System (PMS) dùng chung, cùng câu trả lời nhận ngày 2026-11-22 rằng PMS làm chung giữa squad với squad, không phải giữa team với team, và câu trả lời của thầy trên Project Discussion ngày 2026-11-23 (mục 1.1) ngày 2026-11-25 (mục 1.2) và ngày 2026-12-08 (mục 1.3). Các đoạn trích giữ nguyên tiếng Anh của tài liệu gốc. Cuối note là danh sách những điểm tài liệu yêu cầu các squad tự thống nhất và những câu hỏi chưa có trả lời.

**Điều hướng:** ⬆ [[assignment-requirements/pms-requirements/00-index|PMS Requirements]] · [[AGENTS|Project Rules]]

## 1. Câu trả lời về cách tổ chức PMS

| Ngày nhận | Câu hỏi | Câu trả lời |
|---|---|---|
| 2026-11-22 | Câu 4 trong email hỏi lecturer về Milestone 1: PMS bắt buộc hay nâng cao, squad nào xây và host, Squad 9 đã có squad đối tác chưa | "PMS là làm chung giữa squad & squad (not team & team)" |
| 2026-11-23 | Câu hỏi chung của team PP và team CP trên Project Discussion (thread 3) | Mục 1.1: hai squad cùng xây; cả bốn team phải đóng góp và nối PMS; contract PMS riêng là bằng chứng ở M1; có mock khi squad đối tác trễ |
| 2026-11-25 | Câu hỏi của team PP Squad 9 về PP-PMS-S02 trên Project Discussion (thread 5) | Mục 1.2: gói 200 USD mỗi năm do provider trả; hết gói thì phòng của provider không còn truy cập được trên các platform của PMS |
| 2026-11-25 | Câu hỏi của một sinh viên Squad 2 trên Project Discussion (thread 6) | Mục 1.2: PMS là tính năng bắt buộc ở Ultimo |
| 2026-12-08 | Câu hỏi về mức Ultimo và PMS trên Project Discussion (thread 18) | Mục 1.3: PMS phải làm với squad khác, mock không tính cho PMS; một team được không tham gia PMS; rating và review phải hiển thị cả trên nền tảng khác; luồng thanh toán cross-platform do nhóm đề xuất rồi bàn với thầy |

Lead Team 18 chuyển lại câu trả lời này ngày 2026-11-22. Nguyên văn email trả lời chưa được lưu trong vault; khi có, dán vào mục này.

Cách hiểu hiện tại: hợp tác về PMS diễn ra giữa các squad. PMS không phải phần việc riêng của một team, và cũng không phải thỏa thuận giữa một team của squad này với một team của squad kia.

### 1.1. Trả lời trên Project Discussion ngày 2026-11-23

Thread 3 của bảng Project Discussion trên Canvas: team PP và team CP của Squad 9 hỏi chung, thầy trả lời lúc 16:51. Nguyên văn các đoạn về PMS:

| Câu hỏi | Câu trả lời |
|---|---|
| Ai xây PMS, có bắt buộc hai squad tích hợp với nhau không | "Two squad will team up to build it. It is compulsory to have all 4 teams in the 2 squads contribute to the development of the PMS. However, if you develop a PMS supporting the requested features on the data of the other squad, e.g., your user can see the rooms of other squads and successfully book it. The team that develops the feature will earn the grade." |
| Team nào nối với PMS (BE-U09) | "The PMS would require every team in the participating Squads to contribute and connect to this PMS. For example, the Customer Portal needs to get the rooms provided by the other Squad from your PMS; the Provider Portal team must publish a room created in its platform to the PMS, so the customers in both squads can access that room. If the feature is missing in any Portal System, the team owns that feature will not get the grade." |
| PMS giữ bản sao dữ liệu phòng hay chỉ chuyển request | "Since this is an Ultra HD feature, you need to develop review the PMS requirements and draft a plan first, then we can discuss your solution, but I will not give the answer." |
| Squad đối tác trễ thì sao | "Every squad has the option to build a mock application for simulating your partner squad system. In case the partner team cannot finish the integration on time, you should build that mock application to prove your system can send/receive data to/from your squad application, but the integration is not finished. In this case, your team will earn the point. However, if you have no mock application to demo the integration, you will get partial points on that feature." |
| Chứng minh ở Milestone 1 rằng hai squad dùng chung PMS | "This will be another API contract that you develop with the other squad. Each of you keep a copy of your PMS contract in your repository." |

Cách hiểu sau ngày 2026-11-23: cả bốn team của hai squad đều phải đóng góp vào PMS và nối với nó; Customer Portal lấy phòng của squad kia từ PMS, Provider Portal đăng phòng của mình lên PMS. Việc PMS lưu gì do hai squad tự đề xuất trong kế hoạch rồi mang tới bàn với thầy.

### 1.2. Trả lời trên Project Discussion ngày 2026-11-25

Nguyên văn các đoạn về PMS:

| Thread | Câu hỏi | Câu trả lời |
|---|---|---|
| 5: team PP Squad 9 hỏi, thầy trả lời lúc 21:57 | "premium membership" trong PP-PMS-S02 có phải gói PMS 200 USD mỗi năm của provider, không phải gói Premium của khách hàng | "The 200 USD year is the fee an accommodation provider pays to have their rooms accessible to any platform participating in the PMS. It is different from the 100 USD subscription of a Customer. Therefore, as you said, the customer subscription does not affect their access right to rooms in the PMS, only when an accommodation provider's subscription ends, their rooms are no longer accessible to all platforms joining the PMS." |
| 6: một sinh viên Squad 2 hỏi, thầy trả lời lúc 22:33 | PMS là yêu cầu nâng cao nhưng có cả mức Simplex và Ultimo, vậy là tính năng thưởng hay thiếu thì bị trừ điểm | "PMS is a mandatory features for Ultimo, that's why it is an "advanced requirements", I think AI can help you build microservice, but a solid PMS, we will see ;)" |

Cách hiểu sau ngày 2026-11-25: gói PMS của provider quyết định phòng của provider có được chia sẻ qua PMS hay không, còn gói của khách hàng không ảnh hưởng. Hết gói thì phòng không còn truy cập được trên mọi platform của PMS. Câu trả lời chưa nói tới booking đã tạo trước khi hết gói. PMS là tính năng bắt buộc khi làm Ultimo.

### 1.3. Trả lời trên Project Discussion ngày 2026-12-08

Thread 18. Nguyên văn các đoạn về PMS. Ngày lấy theo comment của Team 18 trên PR #12 của repository này; nội dung do Squad 9 chép từ Canvas ngày 2026-12-11.

| Câu hỏi | Câu trả lời |
|---|---|
| PMS bằng mock có đủ cho Ultimo không, hay bắt buộc làm với squad khác | "No, the PMS must be done with another Squad. A PMS is a demonstration of cross-squad collaboration requiring each team to negotiate, collaborate, and design a shared property management system. Using a Mock System does not demonstrate the exceptional collaboration skills of your team. Mock system is a Simplex integration requirement applied to other Simplex to Ultimo features, not the PMS." |
| Customer Portal có phải làm PMS không | "CP is required to show the Providers and Rooms from the PMS partner. Note that any team can decide to not work on the PMS, and that does not affect the other team or collaborated squad." "For example, if CP of Squad 1 does not join the PMS. Then PP of Squad 1 can still provide the list of rooms and process the booking requests from Squad 2. Squad 2 CP will be required to display the providers and accommodations from the PP of Squad 1." "If PP of Squad 1 does not join the PMS, then CP of Squad 1 is required to show display the providers and accommodations from the PP of Squad 2." |
| Rating và review có phải chia sẻ qua nền tảng khác không | Thầy trích đoạn giới thiệu của hai SRS (mục 2.2) rồi viết: "This mean, to get the full grade, the ratings and reviews must be displayed to the customers of another platform as well." |
| Ai thu tiền, giữ escrow và hoàn tiền cho booking cross-platform | "This is an Ultra HD requirement, so you should analyze the problem, propose a direction, and then we can discuss your solution. I will not give the hints at this point ;)" |

Cách hiểu sau ngày 2026-12-08: câu về mock mới hơn câu ngày 2026-11-23 (mục 1.1), nên mock không còn được tính cho PMS. Một team được chọn không tham gia PMS mà không ảnh hưởng team khác; thread nói ví dụ với hai squad và không nêu tên Squad 4. Rating và review phải hiển thị trên nền tảng khác. Cách thanh toán (PM13) cần mang tới bàn với thầy.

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
| 7 | Cách đưa rating và review của khách hàng sang các platform đối tác cùng với phòng được chia sẻ | Mục 1 của hai SRS | Chưa thống nhất. Thầy xác nhận 2026-12-08 là bắt buộc để đạt điểm tối đa (mục 1.3) |
| 8 | Cách dùng chung Machine 5 cho PMS và database/cache của PMS | DEP-U05 | Chưa thống nhất |
| 9 | Nơi lưu contract PMS giữa các squad | PP-PMS-S01 (Required evidence nhắc tới "two-squad contract") | Thầy trả lời 2026-11-23: mỗi squad giữ một bản trong repo của mình (mục 1.1). Còn chốt folder cụ thể |

## 4. Câu hỏi chưa có trả lời

Câu 1 cũ (PMS bắt buộc hay chỉ là yêu cầu nâng cao) đã có trả lời ngày 2026-11-23: cả bốn team phải đóng góp, và team nào thiếu tính năng thì không có điểm tính năng đó (mục 1.1).

Câu 2 cũ (squad đối tác của Squad 9 là squad nào) đã có trả lời ngày 2026-11-24, do lead Team 18 báo: squad đối tác là Squad 10, gồm Team 19 và Team 20. Squad 10 ở sub-region Đông Á và bán phòng ở Hàn Quốc và Nhật Bản, còn Squad 9 ở Đông Nam Á với Việt Nam và Thái Lan; cả hai thuộc region APAC.

Squad 10 xác nhận hai nước Hàn Quốc và Nhật Bản qua tin nhắn riêng với lead Team 18 ngày 2026-11-29. Hiện không còn câu hỏi nào chưa có trả lời.

## 🔗 Liên kết kiến thức
- [[assignment-requirements/00-index|Assignment Requirements]]
- [[assignment-requirements/milestone-2/01-milestone-2-overview|Milestone 2 Overview]]
- [[AGENTS|Project Rules and State]]
- [[technical-documents/devops/00-index|DevOps]]
