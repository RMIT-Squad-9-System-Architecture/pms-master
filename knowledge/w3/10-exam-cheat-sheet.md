---
tags: [cheat-sheet, exam, w3]
aliases: [W3 Cheat Sheet, Week 3 Exam Review, Ôn thi W3]
---
# 📝 W3 Cheat Sheet — Ôn thi Architecture Styles & Frontend Architecture

> [!abstract] TL;DR
> Một trang ôn nhanh toàn bộ tuần 3: **13 architectural styles** (Qualities / Uses / Cautions), **Modular Monolith**, **Client-server (a)–(e)**, **3 kiến trúc frontend** và pros/cons, **Modularizing React** (5 giai đoạn, 9 bước, 5 lợi ích), **Headless Component** (định nghĩa, hook vs context, ưu nhược), cùng **câu hỏi tự luyện** có đáp án.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/09-lab-update-delete-user|Lab Update & Delete]]

## 📑 Mục lục

| # | Phần |
|---|---|
| 1 | [[#1. Architectural styles — 1 dòng mỗi style]] |
| 2 | [[#2. Những cặp dễ nhầm]] |
| 3 | [[#3. Frontend architectures]] |
| 4 | [[#4. Modularizing React — nhớ nhanh]] |
| 5 | [[#5. Headless Component — nhớ nhanh]] |
| 6 | [[#6. Câu hỏi tự luyện]] |

---

## 1. Architectural styles — 1 dòng mỗi style

Định nghĩa: style = **family of systems** + **vocabulary of components & connectors** + **constraints on component boundaries**.

| Style | Connector | Qualities | Typical uses | Cautions |
|---|---|---|---|---|
| **Main & subroutines** | Procedure call | Modularity (nếu giữ interface) | Chương trình nhỏ | Scale kém, data structure mơ hồ, khó bảo trì khi mở rộng |
| **Object-oriented** | Method call, polymorphism; data = method args | Data integrity, abstraction, chia bài toán | Dữ liệu phức tạp động, thực thể thật | Khó phân tán, chậm cho scientific computing, coupling qua constructor |
| **Batch-sequential** | Toàn bộ output bước trước | — (1 chương trình chạy tới xong) | Giao dịch tài chính | Ngắt quãng, không tương tác, không feedback |
| **Pipe-and-filter** | Pipe do OS định tuyến; stream text | Filter độc lập, ghép tùy ý | Tiện ích OS (Unix) | Không hợp tương tác / dữ liệu phức tạp |
| **Layered** | Gọi tầng dưới | Tầng dưới tổng quát; strict = chỉ tầng kề | Web app, OS | (xem Modular Monolith) |
| **Client-server** | Request/response | Tập trung tính toán, nhiều client | Client đơn giản, cần toàn vẹn dữ liệu, tính toán đắt | Bandwidth, latency, lag; client không nói chuyện nhau |
| **Virtual machine** | Interpreter | (chỉ nêu tên) | JVM, interpreter | — |
| **Blackboard / Rule-based** | Kho chung / luật IF-THEN | (chỉ nêu tên) | AI, hệ chuyên gia | — |
| **Publish-subscribe** | Đăng ký + broadcast | Loose coupling | Kafka, RabbitMQ, GCP Pub/Sub, Amazon SNS | Khó trace, phụ thuộc broker |
| **Event-based** | Event bus, async, push/pull | Highly scalable, dễ tiến hóa, heterogeneous | UI, financial markets, sensor networks | Không đảm bảo xử lý, event ngập client |
| **Peer-to-peer** | Overlay network + DHT | Phi tập trung, scalable, chịu lỗi node | File sharing | Security, time criticality, resource discovery |

**Implicit invocation:** luồng điều khiển **đảo ngược**; dùng trong **MVC** và **WebSphere**.

**Modular Monolith** Pros: simplified deployment · stronger data consistency · team collaboration · faster dev & deploy · hỗ trợ chuyển sang microservice. Cons: potential tight coupling · limited scalability · khó encapsulation hoàn toàn.

**Client-server (a)–(e):** a = client giữ một phần UI · b = client giữ toàn bộ UI · c = UI + một phần app · d = UI + toàn bộ app · e = UI + app + một phần DB. Từ a → e: client **dày dần**.

---

## 2. Những cặp dễ nhầm

| Cặp | Khác nhau ở |
|---|---|
| Batch-sequential vs Pipe-and-filter | Chờ **xong hẳn** vs **đồng thời** theo stream |
| Pub-sub vs Event-based | Đăng ký **topic** + publisher giữ registrations vs emit lên **bus** bất đồng bộ |
| Layered vs Modular Monolith | Chia **ngang theo kỹ thuật** vs chia **dọc theo nghiệp vụ** (vẫn 1 deployable) |
| Layer-based vs Modularized (frontend) | Thư mục `component/hook/service` vs thư mục mỗi **tính năng** chứa cả 3 |
| Modularized vs Headless | Mỗi module tự viết lưới/logic (lặp) vs **template dùng chung nhận hook/service + UI qua props** |
| Hook vs Context headless | Không đụng DOM, không UI mặc định vs có UI mặc định (`button/ul/li`), tùy biến qua `as` |
| Gateway/ACL vs Strategy | Cô lập **nguồn dữ liệu ngoài** (fetch + convert) vs thay **thuật toán** (làm tròn theo nước) |

---

## 3. Frontend architectures

| | Layer-based | Modularized Component | Headless UI |
|---|---|---|---|
| Thư mục | `pages/ component/ ui/ hook/ service/` | `pages/ components/<feature>/{ui,hook,service}` `ui/` | như Modularized; `reusable/` chứa atomic **và headless** |
| C4 container vẽ | Component layer · Hook layer · Service layer | Component group **theo business capability** | + Reusable truyền/nhận hook & UI |
| PROS | Dễ setup, dễ học · tách rõ concerns · dễ thêm layer (socket, sub-component) | Ít context switching · tách rõ · dễ thêm component **và** layer · tái dùng tiện | Hết lặp code · một template cho mọi dữ liệu |
| CONS | Thư mục phình · context switching · tái dùng bất tiện (copy nhiều tầng) | Khó chọn ranh giới module · **lặp code** khi cùng mẫu UI/hook/service khác dữ liệu | Học khó hơn, thêm indirection |

**Standard layers:** asset · context (global state) · util · security · config (backend URL) · route · (axios/interceptors).

**Headless Table (slide 18):** lấy **UI card** từ User Card; **hook** lấy **service** từ User Table; gọi hook để lấy dữ liệu → render user, product, bất kỳ.

**Quy tắc lab:** pages chỉ dùng UI của module · module không import nhau, gặp qua **shared state** · chỉ **service** biết URL · **business imports headless, never reverse** · headless không có service · Google login = **redirect**.

---

## 4. Modularizing React — nhớ nhanh

| Mục | Nội dung |
|---|---|
| Thông điệp | React là **library cho view**; tách view / non-view, chia non-view theo trách nhiệm |
| 5 giai đoạn | Single component → Multiple components → State with hooks → Business models → Layered frontend |
| 9 bước Payment | Code gốc → `usePaymentMethods` → `PaymentMethods` (pure) → class `PaymentMethod` → donate → `useRoundUp` + `DonationCheckbox` → JP/DK = **shotgun surgery** → **Strategy** `PaymentStrategy`/`CountryPayment` → `fetchPaymentMethods` = **ACL/gateway** |
| Refactoring dùng | Extract Function · Extract Class · Replace Conditional with Polymorphism · Inline Class |
| 5 lợi ích | Maintainability · Modularity · Readability · Scalability · Migrate to other tech stack |
| Câu nhớ | *Views change more frequently than non-view logic* · *Hook = state machine behind a view* · *React view is only one of the consumers of your non-view code* |

---

## 5. Headless Component — nhớ nhanh

| Mục | Nội dung |
|---|---|
| Định nghĩa | Component (thường là **hook**) chỉ lo **logic + state**, **không quy định UI** — "brains" không "looks" |
| 5 lý do dropdown phức tạp | Accessibility · Keyboard navigation · Async data · UI variations/theming · Extending features |
| Ví dụ | `useDropdown` → `isOpen`, `toggleDropdown`, `handleKeyDown`, `selectedItem`, `selectedIndex`, `getAriaAttributes` |
| Test | `renderHook` + `act`; fake component `SimpleDropdown` + `userEvent` |
| Cách khác | Render props, HOC (cũ); **Context API** + `as` prop (declarative) |
| Remote data | `useService(fetchFn)` → `loading, error, data` |
| Benefits | Reusability (DRY) · Separation of concerns · Flexibility |
| Challenges | Learning curve · thêm indirection |
| Gốc | MVVM, **Presentation Model**; React có jsdom/Cypress và **unidirectional data flow** nên hai lý do cũ (test, sync) bớt quan trọng, còn lại lý do **phân trách nhiệm** |
| Vue | **Renderless component** |
| Thư viện | React ARIA · Headless UI · React Table · Downshift |

---

## 6. Câu hỏi tự luyện

| # | Câu hỏi | Đáp án ngắn |
|---|---|---|
| 1 | Ba yếu tố định nghĩa một architectural style? | Family of systems có chung tổ chức; vocabulary components & connectors; constraints trên boundary. |
| 2 | Vì sao Main & subroutines khó bảo trì khi mở rộng? | Dữ liệu không rõ chủ sở hữu, mọi hàm phụ thuộc chung → thay đổi lan rộng; scale kém. |
| 3 | OO có cautions gì? | Khó phân tán; kém hiệu quả tính toán khoa học; coupling cao qua constructor, khó hiểu. |
| 4 | Batch-sequential hợp dùng ở đâu, vì sao không hợp hệ tương tác? | Giao dịch tài chính theo lô; mỗi bước phải xong hẳn, không feedback giữa các chương trình. |
| 5 | Điểm mạnh nhất của pipe-and-filter? | Filter độc lập, ghép thành chuỗi mới tùy ý (Unix pipes). |
| 6 | Strict layered nghĩa là gì? | Tầng chỉ gọi tầng liền kề. |
| 7 | Modular Monolith giải quyết vấn đề gì của layered? | Tính năng rải nhiều tầng, service gọi chéo tùy ý; gom theo nghiệp vụ với interface rõ, team sở hữu module. |
| 8 | Khi nào dùng client-server? | Client đơn giản, toàn vẹn dữ liệu quan trọng, tính toán đắt. Cẩn thận băng thông/độ trễ. |
| 9 | "Flow of control reversed" trong implicit invocation nghĩa là? | Bên phát không gọi bên nhận; chỉ thông báo, bên quan tâm tự phản ứng (MVC: model báo view). |
| 10 | Hai rủi ro của event-based? | Không đảm bảo event được xử lý; event có thể làm quá tải client. |
| 11 | Chat app chỉ P2P gặp vấn đề gì? | Gửi cho peer offline; tìm IP khi peer đổi mạng → cần DHT/server (resource discovery). |
| 12 | Ba nhược điểm của Layer-based frontend? | Thư mục phình; context switching; tái dùng phải copy nhiều tầng. |
| 13 | Nhược điểm của Modularized mà Headless giải quyết? | Lặp code khi nhiều component cùng mẫu UI/hook/service nhưng khác dữ liệu. |
| 14 | Trong Headless UI, ai cung cấp service và UI card cho Headless Table? | Component nghiệp vụ (User Table truyền Get User service + User Card). |
| 15 | Vì sao tách view và non-view? | View đổi thường xuyên hơn; tách giúp tập trung, test, tái dùng logic. |
| 16 | Shotgun surgery là gì, sửa thế nào trong bài Payment? | Một thay đổi phải sửa nhiều nơi (if countryCode); Extract Class + Replace Conditional with Polymorphism → `CountryPayment`. |
| 17 | `fetchPaymentMethods` đóng vai trò gì? | Anti-Corruption Layer / gateway: fetch + convert, cấu trúc remote đổi chỉ sửa 1 file. |
| 18 | Hook headless khác context headless ở điểm nào? | Hook không đụng DOM, không UI mặc định; context có UI mặc định và tùy biến bằng `as`. |
| 19 | Hai lý do lịch sử tách UI/logic nay ít quan trọng trong React? | Testing (đã có jsdom, Cypress headless) và đồng bộ dữ liệu (unidirectional data flow). |
| 20 | Vì sao không gọi hook trong `UserCardEdit` khi dùng `useRef` (Lab)? | Hook không được gọi trong điều kiện/vòng lặp; UserCardEdit render có điều kiện → định nghĩa ở UserCard. |
| 21 | `e.preventDefault()` trong `updateUser` để làm gì? | Chặn form submit reload trang. |
| 22 | 5 lưu ý khi Delete? | Error handling, UX (confirm/loading), optimistic update, security endpoint, testing. |

---

## 🔗 Liên kết kiến thức
- [[w3/01-architectural-styles/01-overview|Architectural Styles]] · [[w3/02-modularizing-react-applications|Modularizing React]] · [[w3/03-headless-component|Headless Component]]
- [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · [[w3/05-demo-code-walkthrough|Demo code]] · [[w3/06-interactive-c4-labs|Interactive labs]]
- [[w3/07-tutorial-vietrice-frontend|Tutorial VietRice]] · [[w3/08-vietrice-frontend-worked-example|Worked example]] · [[w3/09-lab-update-delete-user|Lab Update & Delete]]
